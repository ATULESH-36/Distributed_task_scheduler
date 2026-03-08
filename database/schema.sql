-- Create schema for distributed task scheduler
-- PostgreSQL Database Schema

-- Drop tables if they exist (for development/testing)
DROP TABLE IF EXISTS job_execution_logs CASCADE;
DROP TABLE IF EXISTS jobs CASCADE;

-- Jobs table - stores job information
CREATE TABLE jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id VARCHAR(255) UNIQUE NOT NULL,
    job_name VARCHAR(255) NOT NULL,
    job_type VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    payload JSONB,
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    scheduled_time TIMESTAMP NOT NULL,
    last_execution_time TIMESTAMP,
    result TEXT,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT status_check CHECK (status IN ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'RETRY', 'CANCELLED', 'DEAD_LETTER'))
);

-- Create indexes for better query performance
CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_scheduled_time ON jobs(scheduled_time);
CREATE INDEX idx_jobs_retry_count ON jobs(retry_count);
CREATE INDEX idx_jobs_created_at ON jobs(created_at);
CREATE INDEX idx_jobs_job_type ON jobs(job_type);
CREATE INDEX idx_jobs_job_id ON jobs(job_id);

-- Job Execution Logs table - tracks execution history and details
CREATE TABLE job_execution_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id VARCHAR(255) NOT NULL,
    attempt_number INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL,
    worker_id VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    execution_time_ms INTEGER,
    result TEXT,
    error_message TEXT,
    stack_trace TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT status_check_logs CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED', 'TIMEOUT')),
    FOREIGN KEY (job_id) REFERENCES jobs(job_id) ON DELETE CASCADE
);

-- Create indexes for job execution logs
CREATE INDEX idx_job_logs_job_id ON job_execution_logs(job_id);
CREATE INDEX idx_job_logs_status ON job_execution_logs(status);
CREATE INDEX idx_job_logs_worker_id ON job_execution_logs(worker_id);
CREATE INDEX idx_job_logs_created_at ON job_execution_logs(created_at);
CREATE INDEX idx_job_logs_attempt ON job_execution_logs(attempt_number);

-- Dead Letter Queue table - for failed jobs that exceeded max retries
CREATE TABLE dead_letter_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id VARCHAR(255) NOT NULL UNIQUE,
    job_name VARCHAR(255) NOT NULL,
    job_type VARCHAR(100) NOT NULL,
    payload JSONB,
    last_error_message TEXT,
    error_count INTEGER DEFAULT 1,
    original_scheduled_time TIMESTAMP,
    moved_to_dlq_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (job_id) REFERENCES jobs(job_id) ON DELETE CASCADE
);

-- Create indexes for dead letter queue
CREATE INDEX idx_dlq_job_id ON dead_letter_queue(job_id);
CREATE INDEX idx_dlq_moved_to_dlq_at ON dead_letter_queue(moved_to_dlq_at);

-- Create a view for job summary statistics
CREATE VIEW job_statistics AS
SELECT
    job_type,
    status,
    COUNT(*) as count,
    AVG(EXTRACT(EPOCH FROM (updated_at - created_at))) as avg_duration_seconds
FROM jobs
GROUP BY job_type, status;

-- Create audit function for updated_at timestamp
CREATE OR REPLACE FUNCTION update_jobs_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger for jobs table
DROP TRIGGER IF EXISTS tr_jobs_updated_at ON jobs;
CREATE TRIGGER tr_jobs_updated_at
    BEFORE UPDATE ON jobs
    FOR EACH ROW
    EXECUTE FUNCTION update_jobs_updated_at();

-- Grant permissions (adjust as needed for your setup)
-- GRANT ALL PRIVILEGES ON TABLE jobs, job_execution_logs, dead_letter_queue TO scheduler_user;
-- GRANT USAGE ON SCHEMA public TO scheduler_user;
