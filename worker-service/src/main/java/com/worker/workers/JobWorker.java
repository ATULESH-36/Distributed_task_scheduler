package com.worker.workers;

import com.common.dto.JobMessage;
import com.common.dto.JobStatusUpdateMessage;
import com.worker.executors.TaskExecutionResult;
import com.worker.executors.TaskExecutor;
import com.worker.executors.TaskExecutorRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Worker service that consumes job messages from RabbitMQ and executes them.
 * This is the core component that processes background tasks.
 */
@Service
public class JobWorker {

    private static final Logger logger = LoggerFactory.getLogger(JobWorker.class);

    private final TaskExecutorRegistry taskExecutorRegistry;
    private final RabbitTemplate rabbitTemplate;
    private final String workerId;

    @Value("${rabbitmq.exchange.status:status-exchange}")
    private String statusExchange;

    @Value("${rabbitmq.routing-key.status:job.status.update}")
    private String statusRoutingKey;

    @Value("${worker.max-retries:3}")
    private int maxRetries;

    @Value("${worker.timeout-ms:300000}")
    private long timeoutMs;

    public JobWorker(TaskExecutorRegistry taskExecutorRegistry, RabbitTemplate rabbitTemplate) {
        this.taskExecutorRegistry = taskExecutorRegistry;
        this.rabbitTemplate = rabbitTemplate;
        this.workerId = "worker_" + UUID.randomUUID().toString().substring(0, 8);
        logger.info("JobWorker initialized with ID: {}", workerId);
    }

    /**
     * Main job processing method.
     * Listens to the job queue and processes incoming job messages.
     * @param jobMessage The job message to process
     */
    @RabbitListener(queues = "${rabbitmq.queue.jobs:job-queue}")
    public void processJob(JobMessage jobMessage) {
        logger.info("Received job message: {} - Type: {}", jobMessage.getJobId(), jobMessage.getJobType());
        
        try {
            // Get the executor for this job type
            TaskExecutor executor = taskExecutorRegistry.getExecutor(jobMessage.getJobType());
            
            if (executor == null) {
                logger.error("No executor found for job type: {}", jobMessage.getJobType());
                publishStatusUpdate(jobMessage, "FAILED", null, 
                                   "No executor found for job type: " + jobMessage.getJobType());
                return;
            }
            
            logger.info("Executing job with executor: {}", executor.getClass().getSimpleName());
            
            // Execute the job
            TaskExecutionResult executionResult = executor.execute(jobMessage);
            
            // Handle execution result
            if (executionResult.isSuccess()) {
                logger.info("Job execution successful: {}", jobMessage.getJobId());
                publishStatusUpdate(jobMessage, "COMPLETED", executionResult.getResult(), null);
            } else {
                logger.warn("Job execution failed: {}", jobMessage.getJobId());
                
                // Check if we should retry
                if (shouldRetry(jobMessage)) {
                    logger.info("Job will be retried: {} (attempt {})", 
                               jobMessage.getJobId(), jobMessage.getAttemptNumber() + 1);
                    publishStatusUpdate(jobMessage, "RETRY", null, executionResult.getErrorMessage());
                } else {
                    logger.error("Job exceeded max retries: {}", jobMessage.getJobId());
                    publishStatusUpdate(jobMessage, "FAILED", null, executionResult.getErrorMessage());
                }
            }
        } catch (Exception e) {
            logger.error("Error processing job: {}", jobMessage.getJobId(), e);
            publishStatusUpdate(jobMessage, "FAILED", null, 
                              "Error processing job: " + e.getMessage());
        }
    }

    /**
     * Publish job status update to the status queue.
     * This sends the result back to the scheduler service.
     * @param jobMessage The original job message
     * @param status The new status
     * @param result The result of execution
     * @param errorMessage Error message if any
     */
    private void publishStatusUpdate(JobMessage jobMessage, String status, 
                                     String result, String errorMessage) {
        try {
            JobStatusUpdateMessage statusUpdate = new JobStatusUpdateMessage(
                    jobMessage.getJobId(),
                    status,
                    result,
                    errorMessage,
                    LocalDateTime.now(),
                    jobMessage.getAttemptNumber()
            );
            
            logger.info("Publishing status update for job: {} - Status: {}", 
                       jobMessage.getJobId(), status);
            
            rabbitTemplate.convertAndSend(statusExchange, statusRoutingKey, statusUpdate);
            
            logger.info("Status update published successfully for job: {}", jobMessage.getJobId());
        } catch (Exception e) {
            logger.error("Error publishing status update for job: {}", jobMessage.getJobId(), e);
        }
    }

    /**
     * Determine if a job should be retried based on current attempt number.
     * @param jobMessage The job message
     * @return true if job should be retried, false otherwise
     */
    private boolean shouldRetry(JobMessage jobMessage) {
        int currentAttempt = jobMessage.getAttemptNumber() != null ? jobMessage.getAttemptNumber() : 1;
        int maxAttempts = jobMessage.getMaxRetries() != null ? jobMessage.getMaxRetries() : maxRetries;
        
        return currentAttempt < maxAttempts;
    }

    /**
     * Get the worker ID
     */
    public String getWorkerId() {
        return workerId;
    }
}
