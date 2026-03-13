package io.timeforge.chroniq.demo.service;

import io.timeforge.chroniq.storage.ExecutionStore;
import io.timeforge.chroniq.storage.model.JobExecutionRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Service to retrieve and analyze job execution history
 */
@Service
public class JobExecutionService {
    private static final Logger logger = LoggerFactory.getLogger(JobExecutionService.class);
    private final ExecutionStore executionStore;

    public JobExecutionService(ExecutionStore executionStore) {
        this.executionStore = executionStore;
    }

    /**
     * Get count of job executions today
     */
    public long getTodayExecutionCount() {
        logger.info("Fetching execution count for today");
        return executionStore.countToday();
    }

    /**
     * Get job execution records for a date range
     */
    public List<JobExecutionRecord> getExecutionHistory(LocalDate from, LocalDate to) {
        logger.info("Fetching execution history from {} to {}", from, to);

        Instant fromInstant = from.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant toInstant = to.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        return executionStore.findBetween(fromInstant, toInstant);
    }

    /**
     * Get job execution records for today
     */
    public List<JobExecutionRecord> getTodayExecutionHistory() {
        logger.info("Fetching execution history for today");
        LocalDate today = LocalDate.now();
        return getExecutionHistory(today, today);
    }

    /**
     * Get summary statistics of job executions
     */
    public JobExecutionSummary getExecutionSummary(LocalDate from, LocalDate to) {
        List<JobExecutionRecord> records = getExecutionHistory(from, to);

        long successCount = records.stream()
                .filter(r -> "SUCCESS".equals(r.getStatus()))
                .count();

        long failureCount = records.stream()
                .filter(r -> "FAILED".equals(r.getStatus()))
                .count();

        long totalDuration = records.stream()
                .mapToLong(JobExecutionRecord::getDurationMs)
                .sum();

        double avgDuration = records.isEmpty() ? 0 : (double) totalDuration / records.size();

        return new JobExecutionSummary(
                records.size(),
                successCount,
                failureCount,
                totalDuration,
                avgDuration
        );
    }

    /**
     * DTO for execution summary statistics
     */
    public static class JobExecutionSummary {
        private final long totalExecutions;
        private final long successCount;
        private final long failureCount;
        private final long totalDurationMs;
        private final double avgDurationMs;

        public JobExecutionSummary(long totalExecutions, long successCount, long failureCount,
                                  long totalDurationMs, double avgDurationMs) {
            this.totalExecutions = totalExecutions;
            this.successCount = successCount;
            this.failureCount = failureCount;
            this.totalDurationMs = totalDurationMs;
            this.avgDurationMs = avgDurationMs;
        }

        public long getTotalExecutions() { return totalExecutions; }
        public long getSuccessCount() { return successCount; }
        public long getFailureCount() { return failureCount; }
        public long getTotalDurationMs() { return totalDurationMs; }
        public double getAvgDurationMs() { return avgDurationMs; }
    }
}

