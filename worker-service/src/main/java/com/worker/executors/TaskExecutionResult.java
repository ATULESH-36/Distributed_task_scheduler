package com.worker.executors;

/**
 * Result of task execution
 */
public class TaskExecutionResult {
    private boolean success;
    private String result;
    private String errorMessage;
    private long executionTimeMs;

    public TaskExecutionResult(boolean success, String result, String errorMessage, long executionTimeMs) {
        this.success = success;
        this.result = result;
        this.errorMessage = errorMessage;
        this.executionTimeMs = executionTimeMs;
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getResult() {
        return result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
}
