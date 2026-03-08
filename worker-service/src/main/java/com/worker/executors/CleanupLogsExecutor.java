package com.worker.executors;

import com.common.dto.JobMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Executor for CLEANUP_LOGS job type.
 * Simulates cleanup of old log files.
 */
@Component
public class CleanupLogsExecutor implements TaskExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CleanupLogsExecutor.class);

    @Override
    public TaskExecutionResult execute(JobMessage jobMessage) throws Exception {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.info("Starting log cleanup for job: {}", jobMessage.getJobId());
            
            String payload = jobMessage.getPayload();
            logger.info("Cleanup payload: {}", payload);
            
            // Simulate cleanup process
            Thread.sleep(200);
            
            String result = "Cleanup completed: 150 old log files removed, freed 5.2GB";
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("Log cleanup completed for job: {} - Duration: {}ms", 
                       jobMessage.getJobId(), duration);
            
            return new TaskExecutionResult(true, result, null, duration);
        } catch (InterruptedException e) {
            logger.error("Log cleanup interrupted for job: {}", jobMessage.getJobId(), e);
            long duration = System.currentTimeMillis() - startTime;
            return new TaskExecutionResult(false, null, "Execution interrupted: " + e.getMessage(), duration);
        } catch (Exception e) {
            logger.error("Error during log cleanup for job: {}", jobMessage.getJobId(), e);
            long duration = System.currentTimeMillis() - startTime;
            return new TaskExecutionResult(false, null, "Error: " + e.getMessage(), duration);
        }
    }

    @Override
    public String getJobType() {
        return "CLEANUP_LOGS";
    }
}
