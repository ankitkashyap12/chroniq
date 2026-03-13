# Chroniq Demo - Quick Start Guide

## Overview

The Chroniq Demo module provides a complete example of using the Chroniq library to:
1. **Schedule Quartz jobs** - both one-time and repeating jobs
2. **Track job executions** - automatically log all job runs with status and metrics
3. **Query execution history** - retrieve and analyze job execution records

## Project Structure

```
chroniq-demo/
├── src/main/java/io/timeforge/chroniq/demo/
│   ├── ChroniqDemoApplication.java          # Main Spring Boot application
│   ├── config/
│   │   └── ChroniqDemoConfiguration.java    # Spring configuration for Chroniq
│   ├── controller/
│   │   └── DemoController.java              # REST API endpoints
│   ├── job/
│   │   ├── SampleJob.java                   # Successful job implementation
│   │   └── FailingJob.java                  # Failing job implementation (for testing)
│   └── service/
│       ├── JobExecutionService.java         # Business logic for tracking and querying
│       └── SchedulerService.java            # Quartz scheduler management
├── src/main/resources/
│   └── application.yml                      # Configuration (H2, Quartz, Logging)
└── DEMO_API.md                              # Detailed API documentation
```

## What Gets Tested

### 1. Job Lifecycle
- ✅ Schedule jobs (one-time and repeating)
- ✅ Execute jobs successfully
- ✅ Handle job failures gracefully
- ✅ Track execution time and duration

### 2. Execution Tracking
- ✅ Record job name, group, service name, instance ID
- ✅ Store start/end times with millisecond precision
- ✅ Capture success/failure status and error messages
- ✅ Automatically attach ChroniqJobListener to scheduler

### 3. Querying & Analytics
- ✅ Get execution count for today
- ✅ Retrieve execution history by date range
- ✅ Calculate success/failure rates
- ✅ Compute average execution duration

## Components

### Jobs

**SampleJob** - Successful job that:
- Logs job execution details
- Simulates work (500ms sleep)
- Completes successfully

**FailingJob** - Job that fails intentionally:
- Throws JobExecutionException
- Tests failure tracking
- Demonstrates error message capture

### Services

**SchedulerService**
- Initializes Quartz Scheduler
- Registers ChroniqJobListener
- Schedules one-time and repeating jobs
- Manages scheduler lifecycle (start/stop)

**JobExecutionService**
- Queries ExecutionStore for execution records
- Retrieves execution history by date range
- Calculates execution statistics (success rate, avg duration)
- Provides summary metrics

### REST API

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/health` | GET | Health check |
| `/scheduler/start` | POST | Start Quartz scheduler |
| `/scheduler/stop` | POST | Stop Quartz scheduler |
| `/jobs/sample` | POST | Schedule one-time job |
| `/jobs/failing` | POST | Schedule failing job |
| `/jobs/sample/repeat` | POST | Schedule repeating job |
| `/executions/today/count` | GET | Get today's execution count |
| `/executions/today` | GET | Get today's executions |
| `/executions/history` | GET | Get execution history (date range) |
| `/executions/summary` | GET | Get execution statistics |

## Quick Test Scenario

1. **Start Application**
   ```bash
   cd /Users/ankit/MyProjects/chroniq-1.0.0
   mvn spring-boot:run -pl chroniq-demo
   ```

2. **Start Scheduler**
   ```bash
   curl -X POST http://localhost:8080/chroniq-demo/api/scheduler/start
   ```

3. **Schedule Jobs**
   ```bash
   # Successful job
   curl -X POST http://localhost:8080/chroniq-demo/api/jobs/sample
   
   # Failing job
   curl -X POST http://localhost:8080/chroniq-demo/api/jobs/failing
   
   # Repeating job
   curl -X POST 'http://localhost:8080/chroniq-demo/api/jobs/sample/repeat?repeatCount=2&intervalSeconds=3'
   ```

4. **Wait for execution** (2-3 seconds)

5. **Query Results**
   ```bash
   # Get count
   curl http://localhost:8080/chroniq-demo/api/executions/today/count
   
   # Get details
   curl http://localhost:8080/chroniq-demo/api/executions/today
   
   # Get statistics
   curl 'http://localhost:8080/chroniq-demo/api/executions/summary?from=2024-03-06&to=2024-03-06'
   ```

## Key Chroniq Integration Points

### 1. ChroniqJobListener Registration
```java
@Configuration
public class ChroniqDemoConfiguration {
    @Bean
    public ChroniqJobListener chroniqJobListener(ExecutionStore executionStore) {
        return new ChroniqJobListener(executionStore, "ChroniqDemo");
    }
}
```

### 2. Listener Attachment to Scheduler
```java
scheduler.getListenerManager().addJobListener(chroniqJobListener);
```

### 3. Automatic Execution Tracking
When a job executes, ChroniqJobListener automatically:
- Captures job metadata (name, group, service, instance)
- Records timing information
- Determines success/failure status
- Stores error messages if job fails

### 4. Querying Execution Data
```java
// Get today's count
long count = executionStore.countToday();

// Get history for date range
List<JobExecutionRecord> records = executionStore.findBetween(from, to);
```

## Database

- **Type**: H2 (Embedded, in-memory)
- **URL**: `jdbc:h2:mem:chroniq`
- **Console**: http://localhost:8080/h2-console

### Tables
- Quartz tables (QRTZ_*) - Job scheduling data
- CHRONIQ_EXECUTIONS - Execution tracking data

## Configuration Highlights

From `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:chroniq
    driverClassName: org.h2.Driver
  quartz:
    job-store-type: jdbc
    jdbc:
      initialize-schema: always
    properties:
      org.quartz.jobStore.class: org.quartz.impl.jdbcjobstore.JobStoreTX
      org.quartz.jobStore.driverDelegateClass: org.quartz.impl.jdbcjobstore.H2Delegate

logging:
  level:
    io.timeforge.chroniq: DEBUG
```

## Testing Scenarios

### Scenario 1: Basic Job Execution
1. Start scheduler
2. Schedule sample job
3. Verify execution recorded in database
4. Check execution count increased

### Scenario 2: Failure Handling
1. Start scheduler
2. Schedule failing job
3. Verify failure recorded with error message
4. Check failure count in statistics

### Scenario 3: Repeating Jobs
1. Start scheduler
2. Schedule repeating job (3 times, 2 second interval)
3. Wait 10 seconds
4. Verify all 3 executions recorded
5. Check total duration is sum of individual executions

### Scenario 4: Date Range Queries
1. Execute multiple jobs
2. Query execution history for today
3. Query execution history for past dates (should be empty)
4. Verify filtering works correctly

## Troubleshooting

**Q: Jobs aren't being tracked**
- A: Ensure scheduler is started with `POST /scheduler/start`
- A: Check that ChroniqJobListener bean is created and registered
- A: Verify database is initialized (check CHRONIQ_EXECUTIONS table exists)

**Q: Can't connect to H2 console**
- A: Ensure application is running on port 8080
- A: Navigate to http://localhost:8080/h2-console
- A: Use connection details: jdbc:h2:mem:chroniq, user: sa, no password

**Q: No executions showing up**
- A: Jobs execute asynchronously; allow 1-2 seconds after scheduling
- A: Check logs for any errors (DEBUG logging is enabled)
- A: Verify with: `GET /executions/today/count`

## Further Development

Potential enhancements to the demo:
- Cron-based job scheduling
- Job parameter support
- Job failure retry logic
- Performance metrics (peak loads, throughput)
- Execution notifications/alerts
- Advanced filtering and search
- Batch job operations

