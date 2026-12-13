package com.aub.smd.report.exception;

/**
 * The report function could not be called or failed.
 * <p>
 * Rules: the message is for logs only; the page shows the generic {@code REPORT_ERROR} (CLAUDE.md §15).
 */
public class ReportUnavailableException extends RuntimeException {

    public ReportUnavailableException(String message) {
        super(message);
    }

    public ReportUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
