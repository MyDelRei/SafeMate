package com.aub.smd.ocr.dto;

/** A stored upload's bytes and Content-Type, for {@code GET /ml/ocr/{id}/image}. */
public record OcrImage(byte[] bytes, String contentType) {
}
