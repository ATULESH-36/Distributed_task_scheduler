import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';
import JobStats from './components/JobStats';
import JobList from './components/JobList';
import JobChart from './components/JobChart';

const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api/v1';

function App() {
  const [stats, setStats] = useState(null);
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState('ALL');

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 5000); // Refresh every 5 seconds
    return () => clearInterval(interval);
  }, []);

  const fetchData = async () => {
    try {
      setError(null);
      
      // Fetch statistics
      const statsResponse = await axios.get(`${API_URL}/jobs/stats/summary`);
      setStats(statsResponse.data);
      
      // Fetch jobs
      const jobsResponse = await axios.get(`${API_URL}/jobs`);
      setJobs(jobsResponse.data);
      
      setLoading(false);
    } catch (err) {
      setError('Failed to fetch data from scheduler');
      console.error(err);
      setLoading(false);
    }
  };

  const handleDeleteJob = async (jobId) => {
    try {
      await axios.delete(`${API_URL}/jobs/${jobId}`);
      fetchData();
    } catch (err) {
      setError('Failed to delete job');
      console.error(err);
    }
  };

  const handleRetryJob = async (jobId) => {
    try {
      await axios.post(`${API_URL}/jobs/${jobId}/retry`);
      fetchData();
    } catch (err) {
      setError('Failed to retry job');
      console.error(err);
    }
  };

  const filteredJobs = filter === 'ALL' ? jobs : jobs.filter(job => job.status === filter);

  return (
    <div className="App">
      <header className="app-header">
        <h1>Distributed Task Scheduler Dashboard</h1>
        <p>Monitor and manage your scheduled jobs</p>
      </header>

      {error && <div className="error-message">{error}</div>}

      {loading ? (
        <div className="loading">Loading...</div>
      ) : (
        <>
          <JobStats stats={stats} />
          
          <div className="dashboard-content">
            <JobChart jobs={jobs} />
            
            <div className="jobs-section">
              <h2>Jobs</h2>
              <div className="filter-controls">
                <button 
                  className={filter === 'ALL' ? 'active' : ''} 
                  onClick={() => setFilter('ALL')}
                >
                  All ({jobs.length})
                </button>
                <button 
                  className={filter === 'PENDING' ? 'active' : ''} 
                  onClick={() => setFilter('PENDING')}
                >
                  Pending ({stats?.pending || 0})
                </button>
                <button 
                  className={filter === 'RUNNING' ? 'active' : ''} 
                  onClick={() => setFilter('RUNNING')}
                >
                  Running ({stats?.running || 0})
                </button>
                <button 
                  className={filter === 'COMPLETED' ? 'active' : ''} 
                  onClick={() => setFilter('COMPLETED')}
                >
                  Completed ({stats?.completed || 0})
                </button>
                <button 
                  className={filter === 'FAILED' ? 'active' : ''} 
                  onClick={() => setFilter('FAILED')}
                >
                  Failed ({stats?.failed || 0})
                </button>
              </div>
              
              <JobList 
                jobs={filteredJobs}
                onDelete={handleDeleteJob}
                onRetry={handleRetryJob}
              />
            </div>
          </div>
        </>
      )}
    </div>
  );
}

export default App;
