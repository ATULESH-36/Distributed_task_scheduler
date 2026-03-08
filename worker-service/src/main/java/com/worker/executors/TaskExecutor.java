package com.worker.executors;

import com.common.dto.JobMessage;

/**
 * Base interface for task executors.
 * Each job type should have a corresponding executor implementation.
 */
public interface TaskExecutor {
    
    /**
     * Execute the task
     * @param jobMessage The job message to execute
     * @return Result of the execution
     * @throws Exception if execution fails
     */
    TaskExecutionResult execute(JobMessage jobMessage) throws Exception;
    
    /**
     * Get the job type this executor handles
     */
    String getJobType();
}
