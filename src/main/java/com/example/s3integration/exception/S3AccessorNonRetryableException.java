package com.example.s3integration.exception;

public class S3AccessorNonRetryableException extends RuntimeException {

    public S3AccessorNonRetryableException(String message, Throwable throwable) {
        super(message, throwable);
    }

}
