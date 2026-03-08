import React from 'react';
import { PieChart, Pie, Cell, Legend, Tooltip, ResponsiveContainer } from 'recharts';
import './JobChart.css';

function JobChart({ jobs }) {
  const statusCounts = {
    PENDING: jobs.filter(j => j.status === 'PENDING').length,
    RUNNING: jobs.filter(j => j.status === 'RUNNING').length,
    COMPLETED: jobs.filter(j => j.status === 'COMPLETED').length,
    FAILED: jobs.filter(j => j.status === 'FAILED').length,
  };

  const data = [
    { name: 'Pending', value: statusCounts.PENDING, color: '#FFA500' },
    { name: 'Running', value: statusCounts.RUNNING, color: '#4285F4' },
    { name: 'Completed', value: statusCounts.COMPLETED, color: '#34A853' },
    { name: 'Failed', value: statusCounts.FAILED, color: '#EA4335' },
  ].filter(item => item.value > 0);

  return (
    <div className="job-chart">
      <h2>Job Distribution</h2>
      <ResponsiveContainer width="100%" height={300}>
        <PieChart>
          <Pie
            data={data}
            cx="50%"
            cy="50%"
            labelLine={false}
            label={({ name, value }) => `${name}: ${value}`}
            outerRadius={80}
            fill="#8884d8"
            dataKey="value"
          >
            {data.map((entry, index) => (
              <Cell key={`cell-${index}`} fill={entry.color} />
            ))}
          </Pie>
          <Tooltip />
          <Legend />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}

export default JobChart;
