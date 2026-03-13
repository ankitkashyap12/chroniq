package io.timeforge.chroniq.demo.controller;

import io.timeforge.chroniq.demo.job.FailingJob;
import io.timeforge.chroniq.demo.job.SampleJob;
import io.timeforge.chroniq.demo.service.JobExecutionService;
import io.timeforge.chroniq.demo.service.SchedulerService;
import io.timeforge.chroniq.storage.model.JobExecutionRecord;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API to demonstrate and test Chroniq job scheduling and execution tracking functionality
 */
@RestController
@RequestMapping("/chroniq-demo/api")
public class DemoController {
    private static final Logger logger = LoggerFactory.getLogger(DemoController.class);

    private final SchedulerService schedulerService;
    private final JobExecutionService jobExecutionService;

    public DemoController(SchedulerService schedulerService, JobExecutionService jobExecutionService) {
        this.schedulerService = schedulerService;
        this.jobExecutionService = jobExecutionService;
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Chroniq Demo");
        return ResponseEntity.ok(response);
    }

    /**
     * Start the Quartz scheduler
     */
    @PostMapping("/scheduler/start")
    public ResponseEntity<Map<String, String>> startScheduler() {
        try {
            schedulerService.startScheduler();
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Scheduler started");
            return ResponseEntity.ok(response);
        } catch (SchedulerException e) {
            logger.error("Failed to start scheduler", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Stop the Quartz scheduler
     */
    @PostMapping("/scheduler/stop")
    public ResponseEntity<Map<String, String>> stopScheduler() {
        try {
            schedulerService.stopScheduler();
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Scheduler stopped");
            return ResponseEntity.ok(response);
        } catch (SchedulerException e) {
            logger.error("Failed to stop scheduler", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Schedule a one-time sample job
     */
    @PostMapping("/jobs/sample")
    public ResponseEntity<Map<String, String>> scheduleSampleJob() {
        try {
            schedulerService.scheduleOneTimeJob("SampleJob", "demo", SampleJob.class);
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Sample job scheduled");
            return ResponseEntity.ok(response);
        } catch (SchedulerException e) {
            logger.error("Failed to schedule sample job", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Schedule a one-time failing job
     */
    @PostMapping("/jobs/failing")
    public ResponseEntity<Map<String, String>> scheduleFailingJob() {
        try {
            schedulerService.scheduleOneTimeJob("FailingJob", "demo", FailingJob.class);
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Failing job scheduled");
            return ResponseEntity.ok(response);
        } catch (SchedulerException e) {
            logger.error("Failed to schedule failing job", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Schedule a repeating sample job
     */
    @PostMapping("/jobs/sample/repeat")
    public ResponseEntity<Map<String, String>> scheduleRepeatingSampleJob(
            @RequestParam(defaultValue = "2") int repeatCount,
            @RequestParam(defaultValue = "5") int intervalSeconds) {
        try {
            schedulerService.scheduleRepeatingJob("RepeatingJob", "demo", SampleJob.class,
                    repeatCount, intervalSeconds);
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Repeating job scheduled");
            return ResponseEntity.ok(response);
        } catch (SchedulerException e) {
            logger.error("Failed to schedule repeating job", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    /**
     * Get execution count for today
     */
    @GetMapping("/executions/today/count")
    public ResponseEntity<Map<String, Long>> getTodayExecutionCount() {
        long count = jobExecutionService.getTodayExecutionCount();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    /**
     * Get execution history for today
     */
    @GetMapping("/executions/today")
    public ResponseEntity<List<JobExecutionRecord>> getTodayExecutions() {
        List<JobExecutionRecord> executions = jobExecutionService.getTodayExecutionHistory();
        return ResponseEntity.ok(executions);
    }

    /**
     * Get execution history for a date range
     */
    @GetMapping("/executions/history")
    public ResponseEntity<List<JobExecutionRecord>> getExecutionHistory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<JobExecutionRecord> executions = jobExecutionService.getExecutionHistory(from, to);
        return ResponseEntity.ok(executions);
    }

    /**
     * Get execution summary statistics
     */
    @GetMapping("/executions/summary")
    public ResponseEntity<Map<String, Object>> getExecutionSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        JobExecutionService.JobExecutionSummary summary =
                jobExecutionService.getExecutionSummary(from, to);

        Map<String, Object> response = new HashMap<>();
        response.put("totalExecutions", summary.getTotalExecutions());
        response.put("successCount", summary.getSuccessCount());
        response.put("failureCount", summary.getFailureCount());
        response.put("totalDurationMs", summary.getTotalDurationMs());
        response.put("avgDurationMs", String.format("%.2f", summary.getAvgDurationMs()));

        return ResponseEntity.ok(response);
    }
}

