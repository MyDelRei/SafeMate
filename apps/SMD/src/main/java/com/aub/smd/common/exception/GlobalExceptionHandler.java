package com.aub.smd.common.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * App-wide error handling: the one place for errors that are not owned by a single module.
 * <p>
 * Empty on purpose (migrate.md §6.5). Module advices that render a module page stay in that module
 * (e.g. {@code ocr/controller/OcrUploadLimitAdvice}). Unhandled errors still go to Boot's {@code error.html}.
 * <p>
 * Rules: never show exception details or stack traces to the user (CLAUDE.md §11.1).
 */
@ControllerAdvice
class GlobalExceptionHandler {
}
