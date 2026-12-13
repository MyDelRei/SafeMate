package com.aub.smd.sml.service;

import com.aub.smd.common.connector.RestTransportException;

/**
 * What one SML call produced: a response (any status), no usable response, or no call at all.
 * <p>
 * Package-private: only {@link SmlClient} and {@link SmlResponseMapper} use it.
 */
sealed interface SmlAttempt {

    record Response(int httpStatus, byte[] body) implements SmlAttempt {

        public boolean isServerError() {
            return httpStatus >= 500 && httpStatus <= 599;
        }
    }

    record NoResponse(RestTransportException.Kind kind, String exceptionName) implements SmlAttempt {
    }

    /** No call made: SMD could not authenticate (e.g. SML_USERNAME / SML_PASSWORD missing). */
    record NotSent(String reason) implements SmlAttempt {
    }

    static NoResponse noResponse(RestTransportException e) {
        return new NoResponse(e.kind(), e.rootCauseName());
    }
}
