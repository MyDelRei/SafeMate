package com.aub.smd.storage.exception;

/**
 * A file could not be written or read.
 * <p>
 * Rules: messages contain paths only, never file content.
 */
public class StorageException extends RuntimeException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
