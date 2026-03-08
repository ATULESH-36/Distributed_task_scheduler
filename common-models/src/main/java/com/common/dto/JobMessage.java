package com.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Message object that represents a job to be processed by workers.
 * This is the contract for communication over RabbitMQ.
 */
public class JobMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @JsonProperty("job_id")
    private String jobId;

    @JsonProperty("job_name")
    private String jobName;

    @JsonProperty("job_type")
    private String jobType;

    @JsonProperty("payload")
    private String payload;

    @JsonProperty("retry_count")
    private Integer retryCount;

    @JsonProperty("max_retries")
    private Integer maxRetries;

    @JsonProperty("scheduled_time")
    private LocalDateTime scheduledTime;

    @JsonProperty("attempt_number")
    private Integer attemptNumber;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    // Constructors
    public JobMessage() {}

    public JobMessage(String jobId, String jobName, String jobType, String payload, 
                     Integer retryCount, Integer maxRetries, LocalDateTime scheduledTime, 
                     Integer attemptNumber, LocalDateTime createdAt) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobType = jobType;
        this.payload = payload;
        this.retryCount = retryCount;
        this.maxRetries = maxRetries;
        this.scheduledTime = scheduledTime;
        this.attemptNumber = attemptNumber;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "JobMessage{" +
                "jobId='" + jobId + '\'' +
                ", jobName='" + jobName + '\'' +
                ", jobType='" + jobType + '\'' +
                ", retryCount=" + retryCount +
                ", maxRetries=" + maxRetries +
                ", attemptNumber=" + attemptNumber +
                '}';
    }
}
