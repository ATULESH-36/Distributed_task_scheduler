package com.worker.executors;

import com.common.dto.JobMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Executor for SEND_EMAIL job type.
 * Simulates sending email notifications.
 */
@Component
public class SendEmailExecutor implements TaskExecutor {

    private static final Logger logger = LoggerFactory.getLogger(SendEmailExecutor.class);

    @Override
    public TaskExecutionResult execute(JobMessage jobMessage) throws Exception {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.info("Starting email execution for job: {}", jobMessage.getJobId());
            
            // Simulate email sending process
            String payload = jobMessage.getPayload();
            logger.info("Email payload: {}", payload);
            
            // Simulate processing time
            Thread.sleep(100);
            
            String result = "Email sent successfully to recipient";
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("Email execution completed for job: {} - Duration: {}ms", 
                       jobMessage.getJobId(), duration);
            
            return new TaskExecutionResult(true, result, null, duration);
        } catch (InterruptedException e) {
            logger.error("Email execution interrupted for job: {}", jobMessage.getJobId(), e);
            long duration = System.currentTimeMillis() - startTime;
            return new TaskExecutionResult(false, null, "Execution interrupted: " + e.getMessage(), duration);
        } catch (Exception e) {
            logger.error("Error executing email task for job: {}", jobMessage.getJobId(), e);
            long duration = System.currentTimeMillis() - startTime;
            return new TaskExecutionResult(false, null, "Error: " + e.getMessage(), duration);
        }
    }

    @Override
    public String getJobType() {
        return "SEND_EMAIL";
    }
}
