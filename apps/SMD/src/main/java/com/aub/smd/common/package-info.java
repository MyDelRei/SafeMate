/**
 * Module <b>Common</b>: the parts every module shares. No business logic here.
 * <p>
 * Uses: nothing (never a feature module). Used by: every module (OPEN module: all its classes are public to all).
 * <p>
 * Folders: config/ (app-wide startup + config) · connector/ (every outbound HTTP call, CLAUDE.md §16) ·
 * exception/ (app-wide error handling). Layout and rules: CLAUDE.md §4, docs/guide/modular-guide.txt.
 */
@ApplicationModule(displayName = "Common", type = ApplicationModule.Type.OPEN)
package com.aub.smd.common;

import org.springframework.modulith.ApplicationModule;
