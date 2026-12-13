package com.aub.smd.sml.dto;

/**
 * Body of {@code POST /api/v1/ocr}: {@code {"type":"img","req":"<base64>","source":"web"}}.
 * <p>
 * Rules: never log or store the base64; {@link #toString()} prints its length only (CLAUDE.md §5, §11.5).
 */
public record OcrRequest(String type, String req, String source) {

    public static final String TYPE_IMAGE = "img";

    public static OcrRequest image(String base64, String source) {
        return new OcrRequest(TYPE_IMAGE, base64, source);
    }

    @Override
    public String toString() {
        return "OcrRequest[type=" + type + ", source=" + source
                + ", req=<" + (req == null ? 0 : req.length()) + " chars>]";
    }
}
