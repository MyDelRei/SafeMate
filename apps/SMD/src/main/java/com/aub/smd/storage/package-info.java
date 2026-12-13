/**
 * Module <b>Storage</b>: validates uploaded images (magic bytes, size) and saves them to disk (CLAUDE.md §5).
 * <p>
 * Uses: common. Used by: ocr (service, dto, exception).
 * <p>
 * Folders: config/ · dto/ · exception/ · service/ (layout and rules: CLAUDE.md §4, docs/guide/modular-guide.txt).
 */
@ApplicationModule(displayName = "Storage", allowedDependencies = { "common" })
package com.aub.smd.storage;

import org.springframework.modulith.ApplicationModule;
