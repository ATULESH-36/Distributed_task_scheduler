# Makefile for distributed task scheduler

.PHONY: help setup build start stop restart clean logs test

help:
	@echo "Distributed Task Scheduler - Makefile Commands"
	@echo "=============================================="
	@echo "setup      - Initial setup (create .env)"
	@echo "build      - Build all services"
	@echo "start      - Start all services"
	@echo "stop       - Stop all services"
	@echo "restart    - Restart all services"
	@echo "clean      - Clean up containers and volumes"
	@echo "logs       - View logs (scheduler)"
	@echo "logs-worker - View worker logs"
	@echo "status     - Show service status"
	@echo "test       - Run tests"

setup:
	@if [ ! -f .env ]; then \
		cp .env.example .env; \
		echo "Created .env file from .env.example"; \
	else \
		echo ".env file already exists"; \
	fi

build:
	docker-compose build

start: setup build
	docker-compose up -d
	@echo "Services started. Check status with: make status"

stop:
	docker-compose down

restart: stop start

clean:
	docker-compose down -v
	@echo "All containers and volumes removed"

logs:
	docker-compose logs -f scheduler-service

logs-worker:
	docker-compose logs -f worker-service-1 worker-service-2

logs-all:
	docker-compose logs -f

status:
	docker-compose ps

test:
	@echo "Testing Scheduler API..."
	@curl -s http://localhost:8080/actuator/health | jq '.'
	@echo "\n✓ Scheduler Service is running"

ps:
	docker ps --filter "name=scheduler"

shell-db:
	docker exec -it scheduler-db psql -U postgres -d scheduler_db

shell-rabbitmq:
	docker exec -it scheduler-rabbitmq /bin/bash

shell-scheduler:
	docker exec -it scheduler-service /bin/bash

dashboard:
	@echo "Opening dashboard at http://localhost:3000"
	@open http://localhost:3000 || xdg-open http://localhost:3000 || echo "Visit http://localhost:3000"

rabbitmq-ui:
	@echo "Opening RabbitMQ UI at http://localhost:15672"
	@open http://localhost:15672 || xdg-open http://localhost:15672 || echo "Visit http://localhost:15672"

scale-workers:
	@read -p "Enter number of workers (default 3): " n; \
	docker-compose up -d --scale worker-service=$$n

health-check:
	@echo "Scheduler Service Health:"
	@curl -s http://localhost:8080/actuator/health | jq '.'
	@echo "\nWorker Service Health:"
	@curl -s http://localhost:8081/actuator/health | jq '.'
	@echo "\nDatabase Connection:"
	@docker exec scheduler-db pg_isready -U postgres
	@echo "\nRabbitMQ Status:"
	@docker exec scheduler-rabbitmq rabbitmq-diagnostics -q ping

example-job:
	@echo "Creating example email job..."
	@curl -X POST http://localhost:8080/api/v1/jobs \
	  -H "Content-Type: application/json" \
	  -d '{ \
	    "job_name": "Welcome Email", \
	    "job_type": "SEND_EMAIL", \
	    "payload": "{\"email\": \"user@example.com\", \"template\": \"welcome\"}", \
	    "scheduled_time": "2026-03-08T12:00:00", \
	    "max_retries": 3 \
	  }' | jq '.'

list-jobs:
	@curl -s http://localhost:8080/api/v1/jobs | jq '.'

job-stats:
	@curl -s http://localhost:8080/api/v1/jobs/stats/summary | jq '.'
