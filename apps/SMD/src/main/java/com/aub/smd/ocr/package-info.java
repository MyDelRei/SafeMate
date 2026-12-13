/**
 * Module <b>ML · OCR</b>: upload an image, store it, run SML OCR, show the result (CLAUDE.md §5).
 * <p>
 * Uses: common, storage (service, dto, exception), sml (service, dto). Used by: nobody.
 * <p>
 * Folders: controller/ · dto/ · exception/ · model/ · service/ (layout and rules: CLAUDE.md §4, docs/guide/modular-guide.txt).
 */
@ApplicationModule(displayName = "ML · OCR", allowedDependencies = { "common", "storage :: service", "storage :: dto", "storage :: exception", "sml :: service", "sml :: dto" })
package com.aub.smd.ocr;

import org.springframework.modulith.ApplicationModule;
