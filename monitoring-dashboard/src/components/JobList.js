import React from 'react';
import './JobList.css';

function JobList({ jobs, onDelete, onRetry }) {
  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleString();
  };

  const getStatusClass = (status) => {
    return `status-${status.toLowerCase()}`;
  };

  return (
    <div className="job-list-container">
      <table className="job-list">
        <thead>
          <tr>
            <th>Job ID</th>
            <th>Job Name</th>
            <th>Type</th>
            <th>Status</th>
            <th>Retries</th>
            <th>Scheduled Time</th>
            <th>Created At</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {jobs.length === 0 ? (
            <tr>
              <td colSpan="8" className="no-jobs">No jobs found</td>
            </tr>
          ) : (
            jobs.map(job => (
              <tr key={job.jobId}>
                <td className="job-id">{job.jobId}</td>
                <td>{job.jobName}</td>
                <td>{job.jobType}</td>
                <td>
                  <span className={`status-badge ${getStatusClass(job.status)}`}>
                    {job.status}
                  </span>
                </td>
                <td>{job.retryCount}/{job.maxRetries}</td>
                <td>{formatDate(job.scheduledTime)}</td>
                <td>{formatDate(job.createdAt)}</td>
                <td className="actions">
                  {job.status === 'FAILED' && (
                    <button 
                      className="btn-retry"
                      onClick={() => onRetry(job.jobId)}
                      title="Retry this job"
                    >
                      Retry
                    </button>
                  )}
                  <button 
                    className="btn-delete"
                    onClick={() => onDelete(job.jobId)}
                    title="Delete this job"
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}

export default JobList;
