package com.aub.smd.ocr.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import com.aub.smd.sml.service.SmlClient;
import com.aub.smd.sml.dto.OcrRequest;
import com.aub.smd.sml.dto.OcrResponse;
import com.aub.smd.sml.dto.OcrResult;
import com.aub.smd.storage.dto.ImageInfo;
import com.aub.smd.storage.service.ImageStorage;
import com.aub.smd.storage.service.ImageValidator;
import com.aub.smd.storage.exception.InvalidImageException;
import com.aub.smd.storage.exception.StorageException;
import com.aub.smd.storage.exception.StoredFileNotFoundException;
import com.aub.smd.ocr.model.OcrSource;
import com.aub.smd.ocr.model.OcrStatus;
import com.aub.smd.ocr.model.OcrUploadEntity;
import com.aub.smd.ocr.model.OcrUploadRepository;
import com.aub.smd.ocr.dto.OcrResultView;
import com.aub.smd.ocr.dto.OcrImage;
import com.aub.smd.ocr.exception.OcrUploadRejectedException;

/**
 * ML → OCR flow: validate, save, record, call SML, record the result (CLAUDE.md §5).
 * <p>
 * Not {@code @Transactional}: each {@code repository.save} is its own short transaction, so the
 * PENDING insert commits before SML is called, the SML call runs outside any transaction, and the
 * final update is a second transaction (§11.4).
 * <p>
 * Rules: save the image before calling SML; a row never stays PENDING; never log base64, bytes or OCR text.
 */
@Service
public class OcrService {

    /** SMD-side code when SMD itself fails after the row exists (e.g. the stored file vanished). */
    public static final String SMD_ERROR = "SMD_ERROR";

    private static final Logger log = LoggerFactory.getLogger(OcrService.class);

    private final ImageValidator validator;
    private final ImageStorage storage;
    private final SmlClient sml;
    private final OcrUploadRepository repository;
    private final JsonMapper json;
    private final Clock clock;

    public OcrService(ImageValidator validator, ImageStorage storage, SmlClient sml,
                      OcrUploadRepository repository, JsonMapper json, Clock clock) {
        this.validator = validator;
        this.storage = storage;
        this.sml = sml;
        this.repository = repository;
        this.json = json;
        this.clock = clock;
    }

    /**
     * Runs the whole flow and returns the new upload id.
     *
     * @throws OcrUploadRejectedException if nothing was stored (bad input or disk failure)
     */
    public long upload(String originalName, byte[] bytes, String sourceValue, boolean detail) {
        // 1. Validate
        OcrSource source = OcrSource.parse(sourceValue).orElseThrow(() ->
                new OcrUploadRejectedException("INVALID_SOURCE", "Source must be one of " + OcrSource.allValues() + "."));
        ImageInfo info;
        try {
            info = validator.validate(bytes);
        } catch (InvalidImageException e) {
            log.info("OCR upload rejected code={} sizeBytes={}", e.code(), bytes == null ? 0 : bytes.length);
            throw new OcrUploadRejectedException(e.code().name(), e.getMessage(), e);
        }

        // 2. Save the file (before SML, so a failing SML still leaves a record)
        String storedPath;
        try {
            storedPath = storage.save(bytes, info.format());
        } catch (StorageException e) {
            log.error("OCR upload could not store file sizeBytes={}", bytes.length, e);
            throw new OcrUploadRejectedException("STORAGE_ERROR", "The image could not be saved. Please try again.", e);
        }

        // 3. Insert PENDING row (transaction 1)
        OcrUploadEntity upload = repository.save(OcrUploadEntity.pending(
                OcrFormat.displayName(originalName), storedPath, info.format().contentType(), info.sizeBytes(),
                info.widthPx(), info.heightPx(), sha256(bytes), source.value(), detail, clock.instant()));
        long id = upload.getId();
        log.info("OCR upload id={} stored sizeBytes={} format={} widthPx={} heightPx={} source={} detail={}",
                id, info.sizeBytes(), info.format(), info.widthPx(), info.heightPx(), source.value(), detail);

        // 4 + 5. Base64 of the stored bytes → SML (no transaction open)
        OcrResult result;
        try {
            String base64 = Base64.getEncoder().encodeToString(storage.read(storedPath));
            result = sml.ocr(OcrRequest.image(base64, source.value()), detail);
        } catch (RuntimeException e) {
            log.error("OCR upload id={} failed before SML answered", id, e);
            upload.markFailed(null, SMD_ERROR, "SMD could not send the image to SML.", null, 0, clock.instant());
            repository.save(upload);
            return id;
        }

        // 6. Update row (transaction 2)
        apply(upload, result);
        repository.save(upload);
        log.info("OCR upload id={} status={} smlRefId={} code={} durationMs={}",
                id, upload.getStatus(), upload.getSmlRefId(), upload.getErrorCode(), upload.getDurationMs());
        return id;
    }

    private void apply(OcrUploadEntity upload, OcrResult result) {
        var now = clock.instant();
        switch (result) {
            case OcrResult.Success s ->
                    upload.markSuccess(s.response().refId(), s.rawJson(), s.durationMs(), now);
            case OcrResult.SmlError e ->
                    upload.markFailed(e.refId(), e.code(), e.message(), e.rawJson(), e.durationMs(), now);
            case OcrResult.Unavailable u ->
                    upload.markFailed(null, u.code(), u.message(), null, u.durationMs(), now);
        }
    }

    /** Upload limit, for the page hint and the browser-side size check. */
    public DataSize maxUploadSize() {
        return validator.maxFileSize();
    }

    /** The result panel of one upload; empty if the id does not exist. */
    public Optional<OcrResultView> result(long id) {
        return repository.findById(id).map(u -> new OcrResultView(u, successData(u)));
    }

    /** Stored SML JSON, pretty printed. Empty if there is no row or SML never answered with JSON. */
    public Optional<String> rawJson(long id) {
        return repository.findById(id)
                .map(OcrUploadEntity::getResponseJson)
                .map(raw -> {
                    try {
                        return json.writerWithDefaultPrettyPrinter().writeValueAsString(json.readTree(raw));
                    } catch (JacksonException e) {
                        return raw;
                    }
                });
    }

    /** The stored image; empty if the row or the file is missing. */
    public Optional<OcrImage> image(long id) {
        return repository.findById(id).flatMap(u -> {
            try {
                return Optional.of(new OcrImage(storage.read(u.getStoredPath()), u.getContentType()));
            } catch (StoredFileNotFoundException e) {
                log.warn("OCR upload id={} stored file is missing", id);
                return Optional.empty();
            }
        });
    }

    private OcrResponse.Data successData(OcrUploadEntity u) {
        if (u.getStatus() != OcrStatus.SUCCESS || u.getResponseJson() == null) {
            return null;
        }
        try {
            return json.readValue(u.getResponseJson(), OcrResponse.class).data();
        } catch (JacksonException e) {
            log.warn("OCR upload id={} stored response_json could not be read", u.getId());
            return null;
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }
    }
}
