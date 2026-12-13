/**
 * Module <b>Back office auth</b>: login, one ADMIN role, DB sessions (5 min idle), activity and security events (CLAUDE.md §14).
 * <p>
 * Uses: common. Used by: nobody.
 * <p>
 * Folders: config/ · controller/ · dto/ · model/ · service/ (layout and rules: CLAUDE.md §4, docs/guide/modular-guide.txt).
 */
@ApplicationModule(displayName = "Back office auth", allowedDependencies = { "common" })
package com.aub.smd.auth;

import org.springframework.modulith.ApplicationModule;
