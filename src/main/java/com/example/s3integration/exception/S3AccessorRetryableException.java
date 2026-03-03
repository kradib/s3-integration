package com.example.s3integration.exception;

public class S3AccessorRetryableException extends RuntimeException {

    public S3AccessorRetryableException(String message, Throwable throwable) {
        super(message, throwable);
    }


}
