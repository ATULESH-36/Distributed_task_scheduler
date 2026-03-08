# Distributed Task Scheduler

A production-style distributed task scheduler system similar to Airflow/Celery/Kubernetes CronJobs, built with Java Spring Boot, RabbitMQ, and PostgreSQL.

## Table of Contents

- [Overview](#overview)
- [Quick Start](#quick-start)
- [Architecture](#architecture)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Docker Deployment](#docker-deployment)
- [Usage Examples](#usage-examples)
- [Monitoring](#monitoring)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

## Quick Start

### Run with Docker Compose (Recommended - 2 minutes)

```bash
cd distributed-task-scheduler
docker-compose up -d
```

Access services:
- **Scheduler API**: http://localhost:8080
- **Dashboard**: http://localhost:3000
- **RabbitMQ Admin**: http://localhost:15672 (guest/guest)

### Run Locally (Manual Setup)

#### 1. Start PostgreSQL & RabbitMQ

```powershell
# PostgreSQL
docker run -d --name postgres-db `
  -e POSTGRES_DB=scheduler_db `
  -e POSTGRES_USER=postgres `
  -e POSTGRES_PASSWORD=postgres `
  -p 5432:5432 `
  postgres:14-alpine

# RabbitMQ
docker run -d --name rabbitmq `
  -e RABBITMQ_DEFAULT_USER=guest `
  -e RABBITMQ_DEFAULT_PASS=guest `
  -p 5672:5672 `
  -p 15672:15672 `
  rabbitmq:3.12-management-alpine

# Initialize database schema
Start-Sleep -Seconds 5
Get-Content "database\schema.sql" | docker exec -i postgres-db psql -U postgres -d scheduler_db
```

#### 2. Build Project

```bash
mvn clean install -DskipTests
```

#### 3. Start Services (in 3 separate terminals)

**Terminal 1 - Scheduler Service (Port 8085):**
```powershell
$env:PATH = $env:PATH + ";C:\Maven\apache-maven-3.9.6\bin"
$env:SERVER_PORT=8085
cd scheduler-service
mvn spring-boot:run
```

**Terminal 2 - Worker 1 (Port 8081):**
```powershell
$env:PATH = $env:PATH + ";C:\Maven\apache-maven-3.9.6\bin"
$env:SERVER_PORT=8081
cd worker-service
mvn spring-boot:run
```

**Terminal 3 - Worker 2 (Port 8082):**
```powershell
$env:PATH = $env:PATH + ";C:\Maven\apache-maven-3.9.6\bin"
$env:SERVER_PORT=8082
cd worker-service
mvn spring-boot:run
```

#### 4. Verify Services

```bash
# Check scheduler health
curl http://localhost:8085/actuator/health

# Create a test job
curl -X POST http://localhost:8085/api/v1/jobs `
  -H "Content-Type: application/json" `
  -d '{
    "job_name": "Test Job",
    "job_type": "SEND_EMAIL",
    "payload": "{\"email\": \"test@example.com\"}",
    "scheduled_time": "2026-03-08T15:30:00",
    "max_retries": 3
  }'

# Get all jobs
curl http://localhost:8085/api/v1/jobs
```

## Overview

The Distributed Task Scheduler is a robust, scalable system for scheduling and executing background tasks across multiple worker instances. It provides:

- ✅ Job scheduling with configurable execution times
- ✅ Distributed worker processing with horizontal scaling
- ✅ Automatic retry mechanism with exponential backoff
- ✅ Dead Letter Queue (DLQ) for failed jobs
- ✅ Comprehensive job status tracking
- ✅ RESTful API for job management
- ✅ Real-time monitoring dashboard
- ✅ Message-based architecture for reliability

## Architecture

### System Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT / API CONSUMER                    │
└────────────────────────────┬────────────────────────────────────┘
                             │
                    ┌────────▼────────┐
                    │  REST API (8080)│
                    │ Scheduler Srv   │
                    └────────┬────────┘
                             │
         ┌───────────────────┼───────────────────┐
         │                   │                   │
    ┌────▼────────────────────▼────────────────────▼──────┐
    │          RabbitMQ Message Broker (5672)             │
    │  ┌──────────────────────────────────────────────┐   │
    │  │ Exchange: job-exchange                       │   │
    │  │ Queue: job-queue (for jobs to execute)       │   │
    │  │ Queue: status-update-queue (status updates)  │   │
    │  │ Queue: job-dlq (dead letter queue)           │   │
    │  └──────────────────────────────────────────────┘   │
    └────┬────────────────────┬────────────────────┬──────┘
         │                    │                    │
    ┌────▼────┐          ┌────▼────┐         ┌────▼────┐
    │ Worker-1│          │ Worker-2│ ...     │ Worker-N│
    │ (8081)  │          │ (8082)  │         │ (8083)  │
    └────────┬┘          └────┬────┘         └──────┬──┘
             │                │                     │
             └────────┬───────┴─────────────────┬───┘
                      │                         │
             ┌────────▼─────────────────────────▼─────┐
             │    PostgreSQL Database (5432)          │
             │  ┌────────────────────────────────┐    │
             │  │ jobs (main job storage)        │    │
             │  │ job_execution_logs (history)   │    │
             │  │ dead_letter_queue (failed jobs)│    │
             │  └────────────────────────────────┘    │
             └────────────────────────────────────────┘
                      │
             ┌────────▼──────────────┐
             │ Monitoring Dashboard  │
             │ (React, Port 3000)    │
             └───────────────────────┘
```

### Component Communication Flow

1. **Job Creation**: Client → Scheduler Service REST API
2. **Job Storage**: Scheduler Service → PostgreSQL
3. **Job Scheduling**: Scheduler Service (scheduled task) → RabbitMQ (job-queue)
4. **Job Processing**: Worker Service ← RabbitMQ (job-queue)
5. **Status Update**: Worker Service → RabbitMQ (status-update-queue)
6. **Status Persistence**: Scheduler Service ← RabbitMQ (status-update-queue) → PostgreSQL
7. **Monitoring**: Dashboard ← Scheduler Service REST API ← PostgreSQL

## Features

### Core Features

- **Job Management**
  - Create, read, update, delete jobs
  - Support for multiple job types (send_email, generate_report, cleanup_logs, etc.)
  - Configurable execution schedules
  - Job priority and retry policies

- **Distributed Processing**
  - Multiple worker instances
  - Load balancing via RabbitMQ
  - Automatic worker discovery
  - Fault-tolerance and failure handling

- **Reliability**
  - Automatic retry (max 3 attempts)
  - Dead Letter Queue for permanently failed jobs
  - Message acknowledgement
  - Idempotent job execution
  - Transaction support

- **Monitoring & Observability**
  - Real-time job status tracking
  - Execution history logging
  - Performance metrics
  - Web dashboard
  - RESTful API for integration

- **Scalability**
  - Horizontal scaling of workers
  - Batch job processing
  - Efficient database indexing
  - Message broker pooling

## Tech Stack

### Backend
- **Framework**: Spring Boot 2.7.14
- **Language**: Java 11
- **Build Tool**: Maven 3.8.1

### Message Broker
- **Primary**: RabbitMQ 3.12
- **Protocol**: AMQP

### Database
- **RDBMS**: PostgreSQL 14
- **ORM**: JPA/Hibernate

### Frontend
- **Framework**: React 18.2
- **Charts**: Recharts
- **HTTP Client**: Axios

### DevOps
- **Containerization**: Docker
- **Orchestration**: Docker Compose
- **Reverse Proxy**: Nginx (for dashboard)

## Project Structure

```
distributed-task-scheduler/
├── common-models/                       # Shared models and DTOs
│   ├── src/main/java/com/common/
│   │   ├── models/
│   │   │   ├── JobStatus.java
│   │   │   └── JobType.java
│   │   └── dto/
│   │       ├── JobMessage.java
│   │       └── JobStatusUpdateMessage.java
│   └── pom.xml
│
├── scheduler-service/                   # Scheduler/Coordinator Service
│   ├── src/main/java/com/scheduler/
│   │   ├── SchedulerServiceApplication.java
│   │   ├── controllers/
│   │   │   └── JobController.java
│   │   ├── services/
│   │   │   ├── JobService.java
│   │   │   ├── JobSchedulerService.java
│   │   │   ├── RabbitMQService.java
│   │   │   └── MessageListenerService.java
│   │   ├── repositories/
│   │   │   ├── JobRepository.java
│   │   │   └── JobExecutionLogRepository.java
│   │   ├── models/
│   │   │   ├── Job.java
│   │   │   └── JobExecutionLog.java
│   │   ├── dto/
│   │   │   ├── CreateJobRequest.java
│   │   │   └── JobResponse.java
│   │   ├── exception/
│   │   │   ├── JobNotFoundException.java
│   │   │   └── JobProcessingException.java
│   │   └── config/
│   │       ├── RabbitMQConfig.java
│   │       └── AppConfig.java
│   ├── src/main/resources/
│   │   └── application.yaml
│   ├── Dockerfile
│   └── pom.xml
│
├── worker-service/                      # Worker Service
│   ├── src/main/java/com/worker/
│   │   ├── WorkerServiceApplication.java
│   │   ├── workers/
│   │   │   └── JobWorker.java
│   │   ├── executors/
│   │   │   ├── TaskExecutor.java
│   │   │   ├── SendEmailExecutor.java
│   │   │   ├── GenerateReportExecutor.java
│   │   │   ├── CleanupLogsExecutor.java
│   │   │   └── TaskExecutorRegistry.java
│   │   ├── exception/
│   │   │   └── JobExecutionException.java
│   │   └── config/
│   │       └── RabbitMQConfig.java
│   ├── src/main/resources/
│   │   └── application.yaml
│   ├── Dockerfile
│   └── pom.xml
│
├── monitoring-dashboard/                # React Dashboard
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── App.js
│   │   ├── App.css
│   │   ├── index.js
│   │   ├── index.css
│   │   └── components/
│   │       ├── JobStats.js
│   │       ├── JobStats.css
│   │       ├── JobChart.js
│   │       ├── JobChart.css
│   │       ├── JobList.js
│   │       └── JobList.css
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── database/                            # Database Schema
│   ├── schema.sql
│   └── init_data.sql
│
└── docker-compose.yml                   # Docker Compose Configuration
```

## Prerequisites

- **Docker** 20.10+ and **Docker Compose** 1.29+
- **Java 11** JDK (for local development)
- **Maven** 3.6+
- **Node.js** 16+ (for dashboard development)
- **Git**

## Setup & Installation

### Option 1: Docker Compose (Recommended for Production)

#### Step 1: Clone the Repository

```bash
git clone https://github.com/yourusername/distributed-task-scheduler.git
cd distributed-task-scheduler
```

#### Step 2: Create Environment File

Create a `.env` file in the root directory:

```bash
cat > .env << EOF
# Database
DB_NAME=scheduler_db
DB_USER=postgres
DB_PASSWORD=postgres123
DB_HOST=postgres
DB_PORT=5432

# RabbitMQ
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_VHOST=/

# Services
SERVER_PORT=8080
EOF
```

#### Step 3: Start All Services

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Check service status
docker-compose ps
```

Services will be accessible at:
- **Scheduler API**: http://localhost:8080
- **Worker-1**: http://localhost:8081
- **Worker-2**: http://localhost:8082
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **Dashboard**: http://localhost:3000

#### Step 4: Verify Services are Running

```bash
# Check Scheduler Service health
curl http://localhost:8080/actuator/health

# Check RabbitMQ
curl http://localhost:15672/api/connections -u guest:guest

# Check Database
psql -h localhost -U postgres -d scheduler_db -c "SELECT version();"
```

### Option 2: Local Development Setup

#### Step 1: Prerequisites Setup

```bash
# Start PostgreSQL
docker run -d \
  --name postgres-scheduler \
  -e POSTGRES_DB=scheduler_db \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:14-alpine

# Start RabbitMQ
docker run -d \
  --name rabbitmq-scheduler \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3.12-management-alpine
```

#### Step 2: Initialize Database

```bash
psql -h localhost -U postgres -d scheduler_db -f database/schema.sql
psql -h localhost -U postgres -d scheduler_db -f database/init_data.sql
```

#### Step 3: Build Common Models

```bash
cd common-models
mvn clean install
cd ..
```

#### Step 4: Start Scheduler Service

```bash
cd scheduler-service
mvn spring-boot:run \
  -Dspring-boot.run.arguments="--spring.datasource.url=jdbc:postgresql://localhost:5432/scheduler_db \
                              --spring.rabbitmq.host=localhost"
```

#### Step 5: Start Worker Services (in separate terminals)

```bash
# Terminal 2
cd worker-service
mvn spring-boot:run --spring.rabbitmq.host=localhost

# Terminal 3 (for second worker instance)
cd worker-service
SERVER_PORT=8082 mvn spring-boot:run --spring.rabbitmq.host=localhost
```

#### Step 6: Start Dashboard (in separate terminal)

```bash
cd monitoring-dashboard
npm install
REACT_APP_API_URL=http://localhost:8080/api/v1 npm start
```

## Configuration

### Scheduler Service Configuration

Edit `scheduler-service/src/main/resources/application.yaml`:

```yaml
scheduler:
  enabled: true                    # Enable/disable scheduler
  scan-interval: 10000            # Scan pending jobs every 10 seconds
  retry-interval: 30000           # Process retries every 30 seconds
  batch-size: 100                 # Max jobs to process per scan

spring:
  jpa:
    hibernate:
      ddl-auto: validate           # Use 'validate' for production
  datasource:
    url: jdbc:postgresql://localhost:5432/scheduler_db
    username: postgres
    password: postgres

rabbitmq:
  host: localhost
  port: 5672
  username: guest
  password: guest
```

### Worker Service Configuration

Edit `worker-service/src/main/resources/application.yaml`:

```yaml
worker:
  max-retries: 3                   # Max retry attempts
  timeout-ms: 300000              # Job timeout (5 minutes)

spring:
  rabbitmq:
    listener:
      simple:
        max-concurrency: 10        # Concurrent job processing
        prefetch: 10               # Prefetch count
```

## API Documentation

### Authentication
Currently, the system does not have authentication enabled. For production, add Spring Security.

### Base URL
- Development: `http://localhost:8080/api/v1`
- Docker: `http://scheduler-service:8080/api/v1`

### Endpoints

#### 1. Create Job

**POST** `/api/v1/jobs`

Create a new scheduled job.

**Request Body:**
```json
{
  "job_name": "Send Welcome Email",
  "job_type": "SEND_EMAIL",
  "payload": "{\"email\": \"user@example.com\", \"template\": \"welcome\"}",
  "scheduled_time": "2026-03-08T15:30:00",
  "max_retries": 3
}
```

**Response:**
```json
{
  "job_id": "job_a1b2c3d4",
  "job_name": "Send Welcome Email",
  "job_type": "SEND_EMAIL",
  "status": "PENDING",
  "payload": "{\"email\": \"user@example.com\", \"template\": \"welcome\"}",
  "retry_count": 0,
  "max_retries": 3,
  "scheduled_time": "2026-03-08T15:30:00",
  "created_at": "2026-03-08T10:00:00",
  "updated_at": "2026-03-08T10:00:00"
}
```

**Status Codes:**
- `201 Created` - Job successfully created
- `400 Bad Request` - Invalid input
- `500 Internal Server Error` - Server error

---

#### 2. List All Jobs

**GET** `/api/v1/jobs`

Retrieve all jobs.

**Response:**
```json
[
  {
    "job_id": "job_a1b2c3d4",
    "job_name": "Send Welcome Email",
    "job_type": "SEND_EMAIL",
    "status": "COMPLETED",
    "retry_count": 0,
    "max_retries": 3,
    "scheduled_time": "2026-03-08T15:30:00",
    "last_execution_time": "2026-03-08T15:30:15",
    "result": "Email sent successfully",
    "created_at": "2026-03-08T10:00:00"
  }
]
```

---

#### 3. Get Job Details

**GET** `/api/v1/jobs/{id}`

Get detailed information about a specific job.

**Path Parameters:**
- `id` (string) - Job ID

**Response:**
```json
{
  "job_id": "job_a1b2c3d4",
  "job_name": "Send Welcome Email",
  "job_type": "SEND_EMAIL",
  "status": "COMPLETED",
  "payload": "{\"email\": \"user@example.com\"}",
  "retry_count": 0,
  "max_retries": 3,
  "scheduled_time": "2026-03-08T15:30:00",
  "last_execution_time": "2026-03-08T15:30:15",
  "result": "Email sent successfully",
  "error_message": null,
  "created_at": "2026-03-08T10:00:00",
  "updated_at": "2026-03-08T15:30:15"
}
```

---

#### 4. Get Jobs by Status

**GET** `/api/v1/jobs/status/{status}`

Get all jobs with a specific status.

**Path Parameters:**
- `status` (string) - One of: PENDING, RUNNING, COMPLETED, FAILED, RETRY, CANCELLED, DEAD_LETTER

**Response:**
```json
[
  {
    "job_id": "job_a1b2c3d4",
    "job_name": "Send Welcome Email",
    "status": "PENDING",
    ...
  }
]
```

---

#### 5. Delete Job

**DELETE** `/api/v1/jobs/{id}`

Delete a specific job.

**Path Parameters:**
- `id` (string) - Job ID

**Response:** `204 No Content`

---

#### 6. Retry Failed Job

**POST** `/api/v1/jobs/{id}/retry`

Retry a failed job if retries are available.

**Path Parameters:**
- `id` (string) - Job ID

**Response:**
```json
{
  "job_id": "job_a1b2c3d4",
  "job_name": "Send Welcome Email",
  "status": "RETRY",
  "retry_count": 1,
  "max_retries": 3,
  ...
}
```

---

#### 7. Get Job Statistics

**GET** `/api/v1/jobs/stats/summary`

Get summary statistics of all jobs.

**Response:**
```json
{
  "pending": 5,
  "running": 2,
  "completed": 150,
  "failed": 3
}
```

---

### Supported Job Types

| Job Type | Description | Executor |
|----------|-------------|----------|
| `SEND_EMAIL` | Send email notifications | SendEmailExecutor |
| `GENERATE_REPORT` | Generate reports | GenerateReportExecutor |
| `CLEANUP_LOGS` | Clean up old log files | CleanupLogsExecutor |
| `DATA_SYNC` | Synchronize data | (Extensible) |
| `BACKUP` | Backup database | (Extensible) |
| `CUSTOM` | Custom job type | (Extensible) |

---

### Job Status Lifecycle

```
PENDING ──────────────────┐
   │                      │
   ├─► RUNNING            │
   │     │                │
   │     ├─► COMPLETED    │
   │     │                │
   │     └─► FAILED       │
   │          │           │
   │          └─► RETRY ──┘
   │
   ├─► CANCELLED
   │
   └─► DEAD_LETTER (max retries exceeded)
```

---

## Docker Deployment

### Pre-built Images

The project includes Dockerfiles for all services. Images are automatically built by Docker Compose.

### Building Images Manually

```bash
# Build Scheduler Service
docker build -t scheduler-service:1.0.0 -f scheduler-service/Dockerfile .

# Build Worker Service
docker build -t worker-service:1.0.0 -f worker-service/Dockerfile .

# Build Dashboard
docker build -t scheduler-dashboard:1.0.0 -f monitoring-dashboard/Dockerfile .
```

### Running Individual Services

```bash
# Run Scheduler Service
docker run -d \
  --name scheduler-service \
  -p 8080:8080 \
  -e DB_HOST=postgres \
  -e RABBITMQ_HOST=rabbitmq \
  scheduler-service:1.0.0

# Run Worker Service
docker run -d \
  --name worker-service-1 \
  -p 8081:8081 \
  -e RABBITMQ_HOST=rabbitmq \
  worker-service:1.0.0
```

### Scaling Workers

To scale the number of worker instances:

```bash
# With Docker Compose
docker-compose up -d --scale worker-service=5

# Or run multiple instances
for i in {1..5}; do
  docker run -d \
    --name worker-service-$i \
    --network scheduler-network \
    -e RABBITMQ_HOST=rabbitmq \
    worker-service:1.0.0
done
```

## Usage Examples

### Example 1: Create and Schedule an Email Job

```bash
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Send Newsletter",
    "job_type": "SEND_EMAIL",
    "payload": "{\"email\": \"subscribers@example.com\", \"template\": \"newsletter_march\"}",
    "scheduled_time": "2026-03-09T10:00:00",
    "max_retries": 3
  }'
```

### Example 2: Create a Report Generation Job

```bash
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Monthly Sales Report",
    "job_type": "GENERATE_REPORT",
    "payload": "{\"report_type\": \"sales\", \"month\": \"march\", \"year\": 2026}",
    "scheduled_time": "2026-03-01T00:00:00",
    "max_retries": 5
  }'
```

### Example 3: Cleanup Logs Job

```bash
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "job_name": "Cleanup Old Logs",
    "job_type": "CLEANUP_LOGS",
    "payload": "{\"days_old\": 30, \"log_dir\": \"/var/logs\"}",
    "scheduled_time": "2026-03-08T02:00:00",
    "max_retries": 2
  }'
```

### Example 4: Monitor Job Execution

```bash
# Check all jobs
curl http://localhost:8080/api/v1/jobs

# Check specific job
curl http://localhost:8080/api/v1/jobs/job_a1b2c3d4

# Check failed jobs
curl http://localhost:8080/api/v1/jobs/status/FAILED

# Get statistics
curl http://localhost:8080/api/v1/jobs/stats/summary
```

### Example 5: Retry Failed Job

```bash
curl -X POST http://localhost:8080/api/v1/jobs/job_a1b2c3d4/retry
```

### Example 6: Delete Job

```bash
curl -X DELETE http://localhost:8080/api/v1/jobs/job_a1b2c3d4
```

---

## Monitoring

### Web Dashboard

Access the React dashboard at `http://localhost:3000`:

- **Job Statistics**: View pending, running, completed, and failed jobs
- **Job List**: Browse all jobs with filters
- **Job Distribution Chart**: Visual pie chart of job statuses
- **Job Actions**: Retry or delete jobs
- **Real-time Updates**: Dashboard refreshes every 5 seconds

### RabbitMQ Management

Access RabbitMQ Management UI at `http://localhost:15672` (credentials: guest/guest):

- **Queues**: Monitor job queues and their depth
- **Connections**: View active connections
- **Exchanges**: Check publish/consume rates
- **Messages**: View message rates and acknowledgements

### Database Monitoring

```bash
# Connect to PostgreSQL
psql -h localhost -U postgres -d scheduler_db

# View job statistics
SELECT status, COUNT(*) as count FROM jobs GROUP BY status;

# View execution history
SELECT j.job_id, j.job_name, l.status, COUNT(*) as attempts 
FROM jobs j 
LEFT JOIN job_execution_logs l ON j.job_id = l.job_id 
GROUP BY j.job_id, l.status;

# View failed jobs
SELECT * FROM jobs WHERE status = 'FAILED' OR status = 'DEAD_LETTER';
```

### Application Logs

```bash
# View Scheduler Service logs
docker-compose logs -f scheduler-service

# View Worker logs
docker-compose logs -f worker-service-1 worker-service-2

# View RabbitMQ logs
docker-compose logs -f rabbitmq
```

### Metrics

Access Spring Boot Actuator metrics:

```bash
# Health checks
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health

# Metrics
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.used
curl http://localhost:8080/actuator/metrics/process.uptime
```

---

## Troubleshooting

### Services Not Starting

```bash
# Check logs
docker-compose logs

# Verify Docker Compose version
docker-compose --version  # Should be 1.29+

# Verify Docker version
docker --version  # Should be 20.10+

# Test connectivity
docker-compose ps
```

### Database Connection Issues

```bash
# Check if PostgreSQL is running
docker exec postgres-scheduler pg_isready

# Connect to database
psql -h localhost -U postgres -d scheduler_db

# Verify schema
psql -h localhost -U postgres -d scheduler_db -c "\dt"
```

### RabbitMQ Connection Issues

```bash
# Check RabbitMQ status
docker exec scheduler-rabbitmq rabbitmq-diagnostics status

# Check connections
curl -u guest:guest http://localhost:15672/api/connections

# Purge queues (if needed)
curl -u guest:guest -X DELETE http://localhost:15672/api/queues/%2F/job-queue
```

### Jobs Not Processing

1. **Check Scheduler is enabled**:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. **Check RabbitMQ queues**:
   ```bash
   curl -u guest:guest http://localhost:15672/api/queues/%2F
   ```

3. **Check Worker logs**:
   ```bash
   docker-compose logs worker-service-1
   ```

4. **Verify job status**:
   ```bash
   curl http://localhost:8080/api/v1/jobs/stats/summary
   ```

### Memory Issues

If services are consuming too much memory:

```bash
# Limit Java heap size in docker-compose.yml
environment:
  JAVA_OPTS: "-Xmx512m -Xms256m"
```

### Port Conflicts

If ports are already in use:

```bash
# Change ports in docker-compose.yml or .env
DB_PORT=5433
RABBITMQ_PORT=5673
SERVER_PORT=8090
```

---

## Contributing

### Adding a New Job Type

1. Create a new executor in `worker-service/executors/`:

```java
@Component
public class MyJobExecutor implements TaskExecutor {
    
    @Override
    public TaskExecutionResult execute(JobMessage jobMessage) throws Exception {
        long startTime = System.currentTimeMillis();
        try {
            // Your job logic here
            return new TaskExecutionResult(true, "Success", null, System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            return new TaskExecutionResult(false, null, e.getMessage(), System.currentTimeMillis() - startTime);
        }
    }
    
    @Override
    public String getJobType() {
        return "MY_JOB_TYPE";
    }
}
```

2. Register it in `TaskExecutorRegistry`
3. Update `JobType.java` enum in common-models
4. Test with sample job

---

## License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## Support

For issues and support:
- Check the [Troubleshooting](#troubleshooting) section
- Review logs: `docker-compose logs`
- Create an issue on GitHub

---

**Last Updated**: March 2026
**Version**: 1.0.0
