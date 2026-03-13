# Chroniq Demo Application

This demo application showcases the functionality of the Chroniq library - a job execution tracking system built on top of Quartz scheduler and Spring Boot.

## Features Tested

### 1. **Job Scheduling**
- Schedule one-time jobs
- Schedule repeating jobs with custom intervals
- Different job types (success and failure scenarios)

### 2. **Job Execution Tracking**
- Automatic tracking of all job executions via `ChroniqJobListener`
- Records include: job name, group, start time, end time, duration, status, and error messages

### 3. **Execution History and Analytics**
- Query execution history for specific date ranges
- Get today's execution count and details
- Retrieve execution statistics (success rate, average duration, etc.)

## API Endpoints

### Scheduler Management

#### Start Scheduler
```bash
POST /chroniq-demo/api/scheduler/start
```
Starts the Quartz scheduler to begin processing jobs.

#### Stop Scheduler
```bash
POST /chroniq-demo/api/scheduler/stop
```
Stops the Quartz scheduler.

### Job Scheduling

#### Schedule One-Time Sample Job
```bash
POST /chroniq-demo/api/jobs/sample
```
Schedules a job that runs immediately and completes successfully.

#### Schedule One-Time Failing Job
```bash
POST /chroniq-demo/api/jobs/failing
```
Schedules a job that runs immediately and fails (for testing failure tracking).

#### Schedule Repeating Job
```bash
POST /chroniq-demo/api/jobs/sample/repeat?repeatCount=2&intervalSeconds=5
```
Schedules a job that repeats multiple times at specified intervals.

**Parameters:**
- `repeatCount` (default: 2): Number of times to repeat the job
- `intervalSeconds` (default: 5): Interval in seconds between executions

### Execution Tracking

#### Get Today's Execution Count
```bash
GET /chroniq-demo/api/executions/today/count
```

**Response:**
```json
{
  "count": 5
}
```

#### Get Today's Executions
```bash
GET /chroniq-demo/api/executions/today
```

**Response:**
```json
[
  {
    "serviceName": "ChroniqDemo",
    "instanceId": "...",
    "jobName": "SampleJob",
    "jobGroup": "demo",
    "startTime": "2024-03-06T10:30:00.000Z",
    "endTime": "2024-03-06T10:30:00.500Z",
    "durationMs": 500,
    "status": "SUCCESS",
    "errorMessage": null
  }
]
```

#### Get Execution History for Date Range
```bash
GET /chroniq-demo/api/executions/history?from=2024-03-01&to=2024-03-06
```

**Parameters:**
- `from`: Start date (ISO format: YYYY-MM-DD)
- `to`: End date (ISO format: YYYY-MM-DD)

#### Get Execution Summary
```bash
GET /chroniq-demo/api/executions/summary?from=2024-03-01&to=2024-03-06
```

**Response:**
```json
{
  "totalExecutions": 10,
  "successCount": 8,
  "failureCount": 2,
  "totalDurationMs": 5000,
  "avgDurationMs": "500.00"
}
```

#### Health Check
```bash
GET /chroniq-demo/api/health
```

**Response:**
```json
{
  "status": "UP",
  "service": "Chroniq Demo"
}
```

## Testing the Demo

### 1. Start the Application
```bash
mvn spring-boot:run -pl chroniq-demo
```

### 2. Start the Scheduler
```bash
curl -X POST http://localhost:8080/chroniq-demo/api/scheduler/start
```

### 3. Schedule Jobs
```bash
# Schedule a successful job
curl -X POST http://localhost:8080/chroniq-demo/api/jobs/sample

# Schedule a failing job
curl -X POST http://localhost:8080/chroniq-demo/api/jobs/failing

# Schedule a repeating job
curl -X POST 'http://localhost:8080/chroniq-demo/api/jobs/sample/repeat?repeatCount=3&intervalSeconds=2'
```

### 4. Query Execution History
```bash
# Get today's execution count
curl http://localhost:8080/chroniq-demo/api/executions/today/count

# Get today's executions
curl http://localhost:8080/chroniq-demo/api/executions/today

# Get summary for a date range
curl 'http://localhost:8080/chroniq-demo/api/executions/summary?from=2024-03-06&to=2024-03-06'
```

## Database

The demo application uses an H2 embedded in-memory database. You can access it at:
```
http://localhost:8080/h2-console
```

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:chroniq`
- Username: `sa`
- Password: (empty)

## Architecture

### Components

1. **SampleJob**: A Quartz Job that executes successfully
2. **FailingJob**: A Quartz Job that throws an exception for testing failure scenarios
3. **SchedulerService**: Manages Quartz scheduler lifecycle and job scheduling
4. **JobExecutionService**: Provides query and analytics capabilities for execution history
5. **DemoController**: REST API endpoints to interact with the system
6. **ChroniqDemoConfiguration**: Spring configuration for Chroniq components

### Key Classes

- `io.timeforge.chroniq.demo.job.SampleJob`: Successful job implementation
- `io.timeforge.chroniq.demo.job.FailingJob`: Failing job implementation
- `io.timeforge.chroniq.demo.service.SchedulerService`: Scheduler management
- `io.timeforge.chroniq.demo.service.JobExecutionService`: Execution tracking and analytics
- `io.timeforge.chroniq.demo.controller.DemoController`: REST API
- `io.timeforge.chroniq.demo.config.ChroniqDemoConfiguration`: Spring configuration

## Tables Created

The following Quartz tables are automatically created in the H2 database:

- `QRTZ_CALENDARS`
- `QRTZ_CRON_TRIGGERS`
- `QRTZ_FIRED_TRIGGERS`
- `QRTZ_JOB_DETAILS`
- `QRTZ_LOCKS`
- `QRTZ_PAUSED_TRIGGER_GRPS`
- `QRTZ_SCHEDULER_STATE`
- `QRTZ_SIMPLE_TRIGGERS`
- `QRTZ_SIMPROP_TRIGGERS`
- `QRTZ_TRIGGERS`
- `CHRONIQ_EXECUTIONS` (Chroniq tracking table)

## Future Enhancements

- Add support for cron-based scheduling
- Implement job pause/resume functionality
- Add metrics and monitoring
- Implement auditing for job modifications
- Add support for job data/context persistence

