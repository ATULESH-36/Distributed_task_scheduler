package com.worker.exception;

/**
 * Exception thrown when a job execution fails.
 */
public class JobExecutionException extends RuntimeException {
    public JobExecutionException(String message) {
        super(message);
    }

    public JobExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
