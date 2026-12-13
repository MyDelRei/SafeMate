package com.aub.smd.ocr.model;

/** Status of an upload: {@code ocr_upload.status} (CHECK constraint in V1). */
public enum OcrStatus {
    PENDING,
    SUCCESS,
    FAILED
}
