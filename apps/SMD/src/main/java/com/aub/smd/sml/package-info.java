/**
 * Module <b>SML client</b>: the only code that calls the SML ML service: token login + OCR (CLAUDE.md §6, §16).
 * <p>
 * Uses: common (connector). Used by: ocr (service, dto).
 * <p>
 * Folders: config/ · dto/ · service/ (layout and rules: CLAUDE.md §4, docs/guide/modular-guide.txt).
 */
@ApplicationModule(displayName = "SML client", allowedDependencies = { "common" })
package com.aub.smd.sml;

import org.springframework.modulith.ApplicationModule;
