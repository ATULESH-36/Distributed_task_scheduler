package com.worker.executors;


import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Registry and factory for task executors.
 * Manages all available executors and provides the appropriate executor for a job type.
 */
@Component
public class TaskExecutorRegistry {

    private static final Logger logger = LoggerFactory.getLogger(TaskExecutorRegistry.class);

    private final Map<String, TaskExecutor> executors;

    public TaskExecutorRegistry(SendEmailExecutor sendEmailExecutor,
                              GenerateReportExecutor generateReportExecutor,
                              CleanupLogsExecutor cleanupLogsExecutor) {
        this.executors = new HashMap<>();
        this.executors.put(sendEmailExecutor.getJobType(), sendEmailExecutor);
        this.executors.put(generateReportExecutor.getJobType(), generateReportExecutor);
        this.executors.put(cleanupLogsExecutor.getJobType(), cleanupLogsExecutor);
        
        logger.info("TaskExecutorRegistry initialized with {} executors", this.executors.size());
    }

    /**
     * Get the executor for a specific job type.
     * @param jobType The type of job
     * @return The executor for the job type, or null if not found
     */
    public TaskExecutor getExecutor(String jobType) {
        TaskExecutor executor = executors.get(jobType);
        if (executor == null) {
            logger.warn("No executor found for job type: {}", jobType);
        }
        return executor;
    }

    /**
     * Get all registered executors
     */
    public Map<String, TaskExecutor> getAllExecutors() {
        return new HashMap<>(executors);
    }

    /**
     * Check if executor exists for job type
     */
    public boolean hasExecutor(String jobType) {
        return executors.containsKey(jobType);
    }
}
