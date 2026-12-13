/**
 * Module <b>Global Report</b>: report catalog (rpt_*), one DB function per report, server-side filters, sort and paging (CLAUDE.md §15).
 * <p>
 * Uses: common. Used by: nobody.
 * <p>
 * Folders: config/ · controller/ · dao/ · dto/ · exception/ · model/ · service/ (layout and rules: CLAUDE.md §4, docs/guide/modular-guide.txt).
 */
@ApplicationModule(displayName = "Global Report", allowedDependencies = { "common" })
package com.aub.smd.report;

import org.springframework.modulith.ApplicationModule;
