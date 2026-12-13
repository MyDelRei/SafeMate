package com.aub.smd.ocr.model;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Allowed values of the Source dropdown: {@code web}, {@code mobile} (CLAUDE.md §5).
 * <p>
 * Rules: sent to SML as-is; any other value is rejected.
 */
public enum OcrSource {

    WEB("web"),
    MOBILE("mobile");

    public static final OcrSource DEFAULT = WEB;

    private final String value;

    OcrSource(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static Optional<OcrSource> parse(String value) {
        return Arrays.stream(values()).filter(s -> s.value.equals(value)).findFirst();
    }

    public static List<String> allValues() {
        return Arrays.stream(values()).map(OcrSource::value).toList();
    }
}
