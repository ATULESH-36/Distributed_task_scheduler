-- Sample data for testing the distributed task scheduler

-- Insert sample pending jobs
INSERT INTO jobs (job_id, job_name, job_type, status, payload, retry_count, max_retries, scheduled_time, created_at, updated_at)
VALUES
    ('job_001', 'Send Welcome Email', 'SEND_EMAIL', 'PENDING', 
     '{"email": "user@example.com", "template": "welcome"}', 0, 3, NOW() + interval '1 minute', NOW(), NOW()),
    ('job_002', 'Generate Monthly Report', 'GENERATE_REPORT', 'PENDING', 
     '{"report_type": "monthly", "month": "March", "year": 2026}', 0, 3, NOW() + interval '5 minutes', NOW(), NOW()),
    ('job_003', 'Cleanup Old Logs', 'CLEANUP_LOGS', 'PENDING', 
     '{"days_old": 30, "log_dir": "/var/logs"}', 0, 3, NOW() + interval '10 minutes', NOW(), NOW());

-- Insert sample completed jobs
INSERT INTO jobs (job_id, job_name, job_type, status, payload, retry_count, max_retries, scheduled_time, last_execution_time, result, created_at, updated_at)
VALUES
    ('job_completed_001', 'Last Email Send', 'SEND_EMAIL', 'COMPLETED', 
     '{"email": "admin@example.com", "template": "report"}', 0, 3, NOW() - interval '1 hour', NOW(), 'Email sent successfully', NOW() - interval '1 hour', NOW()),
    ('job_completed_002', 'Backup Database', 'BACKUP', 'COMPLETED', 
     '{"database": "prod_db", "backup_type": "full"}', 0, 3, NOW() - interval '2 hours', NOW() - interval '1 hour', 'Backup completed', NOW() - interval '2 hours', NOW());
