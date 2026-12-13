package com.aub.smd.storage.service;

import org.springframework.util.unit.DataSize;

import com.aub.smd.storage.dto.ImageFormat;
import com.aub.smd.storage.dto.ImageInfo;
import com.aub.smd.storage.exception.InvalidImageException;


/**
 * SMD-side upload checks (CLAUDE.md §5 step 1): not empty, not larger than the limit,
 * real PNG / JPEG / WEBP by magic bytes.
 * <p>
 * Width/height are read from the header for display and the DB; if they cannot be read the
 * image is still accepted (SML decides whether it is readable).
 * <p>
 * Rules: check nothing else here; e.g. the min-width rule (200 px) belongs to SML.
 */
public class ImageValidator {

    private final DataSize maxFileSize;

    public ImageValidator(DataSize maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public DataSize maxFileSize() {
        return maxFileSize;
    }

    /**
     * Checks one upload.
     *
     * @throws InvalidImageException with a code and a message that is safe to show
     */
    public ImageInfo validate(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new InvalidImageException(InvalidImageException.Code.EMPTY_FILE,
                    "The file is empty.");
        }
        if (bytes.length > maxFileSize.toBytes()) {
            throw new InvalidImageException(InvalidImageException.Code.IMG_TOO_LARGE,
                    "The file is larger than " + maxFileSize.toMegabytes() + " MB.");
        }
        ImageFormat format = ImageFormat.detect(bytes).orElseThrow(() -> new InvalidImageException(
                InvalidImageException.Code.UNSUPPORTED_FORMAT,
                "The file is not a PNG, JPEG or WEBP image."));

        int[] size = ImageDimensions.read(format, bytes);
        Integer width = size == null ? null : size[0];
        Integer height = size == null ? null : size[1];
        return new ImageInfo(format, bytes.length, width, height);
    }
}
