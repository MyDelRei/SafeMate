package com.aub.smd.sml.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aub.smd.common.connector.AuthConfig;
import com.aub.smd.common.connector.RestAuthException;
import com.aub.smd.common.connector.RestConnector;
import com.aub.smd.common.connector.RestRequest;
import com.aub.smd.common.connector.RestResponse;
import com.aub.smd.common.connector.RestTransportException;
import com.aub.smd.sml.dto.OcrRequest;
import com.aub.smd.sml.dto.OcrResult;

/**
 * Calls SML through a {@link RestConnector}: the only code in SMD that does (CLAUDE.md §4 rule 2).
 * <p>
 * Never throws for SML problems: every outcome is an {@link OcrResult}.
 * Authenticated with SML's bearer token ({@code SmlTokenAuth}): login when needed, one re-login + retry on 401.
 * Retries <b>once</b> on HTTP 5xx; no retry on other 4xx, timeout or connection refused (§6).
 * <p>
 * Rules: logs ids, statuses, codes and durations only; never the request or response body, or the token.
 */
public class SmlClient {

    static final String OCR_PATH = "/api/v1/ocr";

    private static final Logger log = LoggerFactory.getLogger(SmlClient.class);

    private final RestConnector connector;
    private final AuthConfig auth;
    private final SmlResponseMapper mapper;

    public SmlClient(RestConnector connector, AuthConfig auth, SmlResponseMapper mapper) {
        this.connector = connector;
        this.auth = auth;
        this.mapper = mapper;
    }

    /**
     * {@code POST /api/v1/ocr}, with {@code ?detail=true} when {@code detail} is set.
     */
    public OcrResult ocr(OcrRequest request, boolean detail) {
        long start = System.nanoTime();
        RestRequest call = RestRequest.post(OCR_PATH)
                .name("sml.ocr")
                .query("detail", detail ? "true" : null)
                .jsonBody(request)
                .retryOnServerError(1)
                .build();
        SmlAttempt attempt;
        int attempts = 1;
        try {
            RestResponse response = connector.exec(call, auth);
            attempts = response.attempts();
            attempt = new SmlAttempt.Response(response.status(), response.body());
        } catch (RestAuthException e) {
            // Login refused (e.g. INVALID_CREDENTIALS, ACCOUNT_LOCKED): keep SML's own error JSON and code.
            attempt = e.response() != null
                    ? new SmlAttempt.Response(e.response().status(), e.response().body())
                    : new SmlAttempt.NotSent(e.getMessage());
        } catch (RestTransportException e) {
            attempt = SmlAttempt.noResponse(e);
        }
        long durationMs = (System.nanoTime() - start) / 1_000_000;

        OcrResult result = mapper.map(attempt, durationMs);
        logResult(result, attempts, detail, request);
        return result;
    }

    private static void logResult(OcrResult result, int attempts, boolean detail, OcrRequest request) {
        int reqChars = request.req() == null ? 0 : request.req().length();
        switch (result) {
            case OcrResult.Success s -> log.info(
                    "SML ocr SUCCESS refId={} durationMs={} attempts={} detail={} reqChars={} responseChars={}",
                    s.response().refId(), s.durationMs(), attempts, detail, reqChars, s.rawJson().length());
            case OcrResult.SmlError e -> log.info(
                    "SML ocr ERROR refId={} httpStatus={} code={} durationMs={} attempts={} detail={} reqChars={}",
                    e.refId(), e.httpStatus(), e.code(), e.durationMs(), attempts, detail, reqChars);
            case OcrResult.Unavailable u -> log.warn(
                    "SML ocr {} httpStatus={} reason=\"{}\" durationMs={} attempts={} reqChars={}",
                    u.code(), u.httpStatus(), u.message(), u.durationMs(), attempts, reqChars);
        }
    }
}
