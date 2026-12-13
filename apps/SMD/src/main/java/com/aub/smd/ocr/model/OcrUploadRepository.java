package com.aub.smd.ocr.model;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads and writes {@link OcrUploadEntity} rows.
 * <p>
 * Rules: no list or paging queries here; lists live in Global Report ("ocr-uploads", CLAUDE.md §4 rule 7).
 */
public interface OcrUploadRepository extends JpaRepository<OcrUploadEntity, Long> {
}
