# Chroniq Demo Module

A complete, working demonstration of the Chroniq job execution tracking library built on Quartz scheduler and Spring Boot.

## 📚 Documentation

Start with one of these guides:

1. **[QUICK_START.md](QUICK_START.md)** - Get up and running in 5 minutes
2. **[DEMO_API.md](DEMO_API.md)** - Complete REST API reference with examples
3. **[IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md)** - Detailed overview of all components

## 🚀 Quick Start

### Start the Application
```bash
cd /Users/ankit/MyProjects/chroniq-1.0.0
mvn spring-boot:run -pl chroniq-demo
```

### Start the Scheduler
```bash
curl -X POST http://localhost:8080/chroniq-demo/api/scheduler/start
```

### Schedule a Job
```bash
curl -X POST http://localhost:8080/chroniq-demo/api/jobs/sample
```

### Check Results (after 2 seconds)
```bash
curl http://localhost:8080/chroniq-demo/api/executions/today
```

## 📋 What's Included

### Java Components (9 files)
- **ChroniqDemoApplication.java** - Main Spring Boot application
- **config/ChroniqDemoConfiguration.java** - Spring configuration
- **job/SampleJob.java** - Successful job implementation
- **job/FailingJob.java** - Failing job implementation (for testing)
- **service/SchedulerService.java** - Quartz scheduler management
- **service/JobExecutionService.java** - Job execution tracking & analytics
- **controller/DemoController.java** - REST API (13 endpoints)
- **listener/DemoApplicationStartupListener.java** - Startup listener
- **util/DemoScenarioRunner.java** - Demo scenario automation

### Configuration
- **application.yml** - H2 database, Quartz, and logging configuration

### Tests
- **ChroniqDemoApplicationTests.java** - Integration tests

## 🌐 REST API Endpoints

### Scheduler Management
- `POST /scheduler/start` - Start the Quartz scheduler
- `POST /scheduler/stop` - Stop the Quartz scheduler

### Job Scheduling
- `POST /jobs/sample` - Schedule a successful job
- `POST /jobs/failing` - Schedule a failing job
- `POST /jobs/sample/repeat?repeatCount=N&intervalSeconds=S` - Schedule repeating job

### Execution Tracking
- `GET /executions/today/count` - Get execution count for today
- `GET /executions/today` - Get all executions for today
- `GET /executions/history?from=YYYY-MM-DD&to=YYYY-MM-DD` - Query by date range
- `GET /executions/summary?from=YYYY-MM-DD&to=YYYY-MM-DD` - Get statistics

### Utilities
- `GET /health` - Health check

## 🧪 Test Scenarios

The demo includes 4 automated test scenarios:

1. **Basic Job** - Single successful job execution
2. **Success and Failure** - Execute both successful and failing jobs
3. **Repeating Jobs** - Job that repeats multiple times
4. **Mixed Jobs** - Complex scenario with multiple job types

Access scenarios via `DemoScenarioRunner` utility class.

## 📊 Key Features Demonstrated

✅ **Job Scheduling**
- One-time job execution
- Repeating jobs with custom intervals
- Job group and name management

✅ **Execution Tracking**
- Automatic capture of job metadata
- Timing information (start, end, duration)
- Success/failure status
- Error message capture

✅ **Query & Analytics**
- Count executions for time periods
- Retrieve detailed execution history
- Calculate success rates
- Compute average execution duration

✅ **Error Handling**
- Exception propagation and logging
- Failure status recording
- Error message persistence

## 🗄️ Database

**Type:** H2 Embedded In-Memory
**Connection:** `jdbc:h2:mem:chroniq`
**Console:** http://localhost:8080/h2-console
**Username:** `sa`
**Password:** (empty)

### Tables Created Automatically
- **Quartz Tables** (QRTZ_*) - Job scheduling
- **CHRONIQ_EXECUTIONS** - Execution tracking
  - id, serviceName, instanceId, jobName, jobGroup
  - startTime, endTime, durationMs, status, errorMessage

## 🔧 Technology Stack

- Spring Boot 3.2.5
- Quartz Scheduler 2.3.2
- H2 Database
- Java 17
- Spring Data JDBC
- Maven

## 📖 Component Structure

```
chroniq-demo/
├── src/main/java/io/timeforge/chroniq/demo/
│   ├── ChroniqDemoApplication.java
│   ├── config/
│   │   └── ChroniqDemoConfiguration.java
│   ├── controller/
│   │   └── DemoController.java (13 API endpoints)
│   ├── job/
│   │   ├── SampleJob.java (successful)
│   │   └── FailingJob.java (failure scenario)
│   ├── listener/
│   │   └── DemoApplicationStartupListener.java
│   ├── service/
│   │   ├── JobExecutionService.java (tracking & analytics)
│   │   └── SchedulerService.java (scheduler management)
│   └── util/
│       └── DemoScenarioRunner.java (test scenarios)
├── src/main/resources/
│   └── application.yml
├── src/test/java/
│   └── ChroniqDemoApplicationTests.java
├── DEMO_API.md (API documentation)
├── QUICK_START.md (Quick start guide)
└── IMPLEMENTATION_SUMMARY.md (Implementation details)
```

## 🎯 Integration with Chroniq

The demo integrates Chroniq through:

1. **Bean Registration**
   ```java
   @Bean
   public ChroniqJobListener chroniqJobListener(ExecutionStore executionStore) {
       return new ChroniqJobListener(executionStore, "ChroniqDemo");
   }
   ```

2. **Listener Registration**
   ```java
   scheduler.getListenerManager().addJobListener(chroniqJobListener);
   ```

3. **Automatic Tracking**
   - ChroniqJobListener intercepts all job executions
   - Records execution details to ExecutionStore
   - Persists data to CHRONIQ_EXECUTIONS table

4. **Query Interface**
   ```java
   // Query captured data
   long count = executionStore.countToday();
   List<JobExecutionRecord> records = executionStore.findBetween(from, to);
   ```

## ✨ Key Highlights

- **Production-Ready** - Complete error handling and logging
- **Well-Documented** - Comprehensive guides and API documentation
- **Testable** - Integration tests and test scenarios included
- **Extensible** - Easy to add custom jobs and functionality
- **Real-Time** - Immediate execution tracking and querying

## 🔍 Troubleshooting

**Q: Jobs aren't being tracked?**
- Ensure scheduler is started: `POST /scheduler/start`
- Check that database is initialized
- Review logs for errors (DEBUG logging enabled)

**Q: Can't access H2 console?**
- Verify application is running on port 8080
- Navigate to: http://localhost:8080/h2-console
- Connection: `jdbc:h2:mem:chroniq`, user: `sa`, no password

**Q: No executions showing?**
- Wait 1-2 seconds for asynchronous execution
- Check count: `GET /executions/today/count`
- Review logs for any errors

## 📝 Next Steps

1. Read [QUICK_START.md](QUICK_START.md) for immediate setup
2. Review [DEMO_API.md](DEMO_API.md) for all available endpoints
3. Examine [IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md) for architecture details
4. Run the application and test via REST API
5. Extend with custom jobs and scenarios

## 📞 Support

For issues or questions, review the comprehensive documentation:
- [DEMO_API.md](DEMO_API.md) - API endpoint reference
- [QUICK_START.md](QUICK_START.md) - Common usage patterns
- [IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md) - Technical details

---

**Ready to explore Chroniq capabilities? Start with:**
```bash
mvn spring-boot:run -pl chroniq-demo
```

