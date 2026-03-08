package com.worker.executors;

import com.common.dto.JobMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Executor for GENERATE_REPORT job type.
 * Simulates report generation.
 */
@Component
public class GenerateReportExecutor implements TaskExecutor {

    private static final Logger logger = LoggerFactory.getLogger(GenerateReportExecutor.class);

    @Override
    public TaskExecutionResult execute(JobMessage jobMessage) throws Exception {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.info("Starting report generation for job: {}", jobMessage.getJobId());
            
            String payload = jobMessage.getPayload();
            logger.info("Report payload: {}", payload);
            
            // Simulate report generation - longer processing
            Thread.sleep(500);
            
            String result = "Report generated successfully and stored in report_storage";
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("Report generation completed for job: {} - Duration: {}ms", 
                       jobMessage.getJobId(), duration);
            
            return new TaskExecutionResult(true, result, null, duration);
        } catch (InterruptedException e) {
            logger.error("Report generation interrupted for job: {}", jobMessage.getJobId(), e);
            long duration = System.currentTimeMillis() - startTime;
            return new TaskExecutionResult(false, null, "Execution interrupted: " + e.getMessage(), duration);
        } catch (Exception e) {
            logger.error("Error generating report for job: {}", jobMessage.getJobId(), e);
            long duration = System.currentTimeMillis() - startTime;
            return new TaskExecutionResult(false, null, "Error: " + e.getMessage(), duration);
        }
    }

    @Override
    public String getJobType() {
        return "GENERATE_REPORT";
    }
}
