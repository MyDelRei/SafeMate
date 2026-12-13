package com.aub.smd.report.config;

import java.time.Duration;

import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Global Report settings: {@code smd.report.*}.
 *
 * @param queryTimeout longest a report function may run (30 s)
 */
@Validated
@ConfigurationProperties("smd.report")
public record ReportProperties(@NotNull Duration queryTimeout) {
}
