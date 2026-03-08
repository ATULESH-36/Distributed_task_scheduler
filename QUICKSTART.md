# Quick Start Guide

## 🚀 Get Running in 5 Minutes

### Prerequisites
- Docker & Docker Compose installed
- Git installed
- Ports 5432, 5672, 8080, 8081, 8082, 3000 available

### Step 1: Clone and Setup (1 min)

```bash
cd distributed-task-scheduler
cp .env.example .env
```

### Step 2: Start Services (2 min)

```bash
docker-compose up -d
```

Wait for all services to be healthy:
```bash
docker-compose ps
```

All containers should show "healthy" or "running".

### Step 3: Verify Installation (1 min)

```bash
# Check Scheduler Health
curl http://localhost:8080/actuator/health

# Check Database
psql -h localhost -U postgres -d scheduler_db -c "SELECT COUNT(*) FROM jobs;"

# Check RabbitMQ
curl -u guest:guest http://localhost:15672/api/aliveness-test/%2F
```

### Step 4: Create Your First Job (1 min)

```bash
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Test Email Job",
    "job_type": "SEND_EMAIL",
    "payload": "{\"email\": \"test@example.com\"}",
    "scheduled_time": "2026-03-08T14:30:00",
    "max_retries": 3
  }'
```

### Step 5: Monitor Execution (Real-time)

Open dashboard in browser: **http://localhost:3000**

Or check via CLI:
```bash
curl http://localhost:8080/api/v1/jobs
curl http://localhost:8080/api/v1/jobs/stats/summary
```

---

## 📊 Service URLs

| Service | URL | Credentials |
|---------|-----|------------|
| **Scheduler API** | http://localhost:8080 | None |
| **Worker 1** | http://localhost:8081 | None |
| **Worker 2** | http://localhost:8082 | None |
| **Dashboard** | http://localhost:3000 | None |
| **RabbitMQ UI** | http://localhost:15672 | guest/guest |
| **Database** | localhost:5432 | postgres/postgres |

---

## 🎯 Common Commands

### View Logs
```bash
docker-compose logs -f scheduler-service      # Scheduler logs
docker-compose logs -f worker-service-1       # Worker logs
docker-compose logs                           # All logs
```

### Scale Workers
```bash
docker-compose up -d --scale worker-service=5  # Run 5 workers
```

### Create Test Jobs

```bash
# Email job
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Send Email",
    "job_type": "SEND_EMAIL",
    "payload": "{\"email\": \"user@example.com\"}",
    "scheduled_time": "2026-03-08T15:00:00"
  }'

# Report job
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Generate Report",
    "job_type": "GENERATE_REPORT",
    "payload": "{\"report_type\": \"sales\"}",
    "scheduled_time": "2026-03-08T15:05:00"
  }'

# Cleanup job
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Cleanup Logs",
    "job_type": "CLEANUP_LOGS",
    "payload": "{\"days_old\": 30}",
    "scheduled_time": "2026-03-08T15:10:00"
  }'
```

### Get Job Info

```bash
# All jobs
curl http://localhost:8080/api/v1/jobs | jq '.'

# Pending jobs
curl http://localhost:8080/api/v1/jobs/status/PENDING | jq '.'

# Job statistics
curl http://localhost:8080/api/v1/jobs/stats/summary | jq '.'
```

### Delete Job

```bash
curl -X DELETE http://localhost:8080/api/v1/jobs/job_123abc
```

### Retry Failed Job

```bash
curl -X POST http://localhost:8080/api/v1/jobs/job_123abc/retry
```

---

## 🛠️ Troubleshooting

### Services Won't Start
```bash
# Check what's running
docker ps -a

# View service logs
docker-compose logs

# Ensure ports are free
lsof -i :5432
lsof -i :5672
lsof -i :8080
```

### Database Connection Issues
```bash
# Connect to database
psql -h localhost -U postgres -d scheduler_db

# Check tables exist
\dt

# View schema
\d jobs
```

### RabbitMQ Issues
```bash
# Check RabbitMQ status
docker exec scheduler-rabbitmq rabbitmq-diagnostics status

# Check queues
curl -u guest:guest http://localhost:15672/api/queues/%2F
```

### Jobs Not Processing
```bash
# Check scheduler logs
docker-compose logs scheduler-service | grep -i "scheduler"

# Check worker logs
docker-compose logs worker-service-1 | grep -i "processing"

# Verify job status
curl http://localhost:8080/api/v1/jobs/stats/summary
```

---

## 📚 Next Steps

1. **Read Documentation**: Check [README.md](README.md) for comprehensive guide
2. **Explore API**: Try different job types and parameters
3. **Monitor Dashboard**: Watch real-time job execution
4. **Scale Workers**: Experiment with multiple workers
5. **Add Custom Jobs**: Implement your own executor
6. **Deploy**: Use provided Dockerfiles for production

---

## 🔗 API Quick Reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/jobs` | Create job |
| GET | `/api/v1/jobs` | List all jobs |
| GET | `/api/v1/jobs/{id}` | Get job details |
| GET | `/api/v1/jobs/status/{status}` | Filter by status |
| POST | `/api/v1/jobs/{id}/retry` | Retry job |
| DELETE | `/api/v1/jobs/{id}` | Delete job |
| GET | `/api/v1/jobs/stats/summary` | Get statistics |

---

## 🎓 Example Workflow

1. **Create Job**: API call → Job stored in database
2. **Scheduler Scans**: Every 10 seconds, checks for pending jobs
3. **Publish to Queue**: Scheduler publishes to RabbitMQ
4. **Worker Consumes**: Worker picks up from queue
5. **Execute**: Worker runs the task
6. **Publish Status**: Worker sends status update to scheduler
7. **Update Database**: Scheduler updates job status
8. **Monitor**: Dashboard shows real-time progress

---

## 🆘 Getting Help

- Check the comprehensive [README.md](README.md)
- Review service logs: `docker-compose logs`
- Visit RabbitMQ UI: http://localhost:15672
- Query database directly for debugging
- Check [IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md) for architecture details

---

**Ready to go!** 🎉

Start creating jobs and watch them execute in real-time via the dashboard.
