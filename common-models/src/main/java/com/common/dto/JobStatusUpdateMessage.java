package com.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Message object for updating job status from worker to scheduler.
 */
public class JobStatusUpdateMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @JsonProperty("job_id")
    private String jobId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("result")
    private String result;

    @JsonProperty("error_message")
    private String errorMessage;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @JsonProperty("attempt_number")
    private Integer attemptNumber;

    // Constructors
    public JobStatusUpdateMessage() {}

    public JobStatusUpdateMessage(String jobId, String status, String result, 
                                  String errorMessage, LocalDateTime updatedAt, 
                                  Integer attemptNumber) {
        this.jobId = jobId;
        this.status = status;
        this.result = result;
        this.errorMessage = errorMessage;
        this.updatedAt = updatedAt;
        this.attemptNumber = attemptNumber;
    }

    // Getters and Setters
    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    @Override
    public String toString() {
        return "JobStatusUpdateMessage{" +
                "jobId='" + jobId + '\'' +
                ", status='" + status + '\'' +
                ", attemptNumber=" + attemptNumber +
                '}';
    }
}
