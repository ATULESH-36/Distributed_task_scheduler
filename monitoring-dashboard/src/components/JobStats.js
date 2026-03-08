import React from 'react';
import './JobStats.css';

function JobStats({ stats }) {
  if (!stats) return null;

  return (
    <div className="job-stats">
      <div className="stat-card pending">
        <h3>Pending</h3>
        <p className="stat-value">{stats.pending}</p>
        <p className="stat-label">Waiting to execute</p>
      </div>
      
      <div className="stat-card running">
        <h3>Running</h3>
        <p className="stat-value">{stats.running}</p>
        <p className="stat-label">In progress</p>
      </div>
      
      <div className="stat-card completed">
        <h3>Completed</h3>
        <p className="stat-value">{stats.completed}</p>
        <p className="stat-label">Successfully finished</p>
      </div>
      
      <div className="stat-card failed">
        <h3>Failed</h3>
        <p className="stat-value">{stats.failed}</p>
        <p className="stat-label">Execution errors</p>
      </div>
    </div>
  );
}

export default JobStats;
