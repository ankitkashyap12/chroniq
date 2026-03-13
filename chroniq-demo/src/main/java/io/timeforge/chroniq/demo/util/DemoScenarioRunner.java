package io.timeforge.chroniq.demo.util;

import io.timeforge.chroniq.demo.job.FailingJob;
import io.timeforge.chroniq.demo.job.SampleJob;
import io.timeforge.chroniq.demo.service.SchedulerService;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Utility class to run demo scenarios and test the Chroniq functionality
 */
@Component
public class DemoScenarioRunner {
    private static final Logger logger = LoggerFactory.getLogger(DemoScenarioRunner.class);

    private final SchedulerService schedulerService;

    public DemoScenarioRunner(SchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    /**
     * Scenario 1: Basic single job execution
     */
    public void runBasicJobScenario() throws SchedulerException, InterruptedException {
        logger.info("=== Running Basic Job Scenario ===");

        schedulerService.startScheduler();
        logger.info("Scheduler started");

        schedulerService.scheduleOneTimeJob("BasicJob", "demo", SampleJob.class);
        logger.info("Job scheduled");

        Thread.sleep(2000);
        logger.info("=== Basic Job Scenario Complete ===");
    }

    /**
     * Scenario 2: Success and failure tracking
     */
    public void runSuccessAndFailureScenario() throws SchedulerException, InterruptedException {
        logger.info("=== Running Success and Failure Scenario ===");

        schedulerService.startScheduler();
        logger.info("Scheduler started");

        schedulerService.scheduleOneTimeJob("SuccessfulJob", "demo", SampleJob.class);
        logger.info("Successful job scheduled");

        Thread.sleep(1000);

        schedulerService.scheduleOneTimeJob("FailingJob", "demo", FailingJob.class);
        logger.info("Failing job scheduled");

        Thread.sleep(2000);
        logger.info("=== Success and Failure Scenario Complete ===");
    }

    /**
     * Scenario 3: Repeating job execution
     */
    public void runRepeatingJobScenario() throws SchedulerException, InterruptedException {
        logger.info("=== Running Repeating Job Scenario ===");

        schedulerService.startScheduler();
        logger.info("Scheduler started");

        schedulerService.scheduleRepeatingJob("RepeatingJob", "demo", SampleJob.class, 3, 2);
        logger.info("Repeating job scheduled to run 4 times with 2-second intervals");

        Thread.sleep(10000);
        logger.info("=== Repeating Job Scenario Complete ===");
    }

    /**
     * Scenario 4: Mixed job types
     */
    public void runMixedJobScenario() throws SchedulerException, InterruptedException {
        logger.info("=== Running Mixed Job Scenario ===");

        schedulerService.startScheduler();
        logger.info("Scheduler started");

        // Schedule multiple successful jobs
        for (int i = 1; i <= 2; i++) {
            schedulerService.scheduleOneTimeJob("SuccessJob" + i, "demo", SampleJob.class);
            logger.info("Success job {} scheduled", i);
        }

        Thread.sleep(1000);

        // Schedule a failing job
        schedulerService.scheduleOneTimeJob("FailJob", "demo", FailingJob.class);
        logger.info("Failing job scheduled");

        Thread.sleep(1000);

        // Schedule a repeating job
        schedulerService.scheduleRepeatingJob("MixedRepeatJob", "demo", SampleJob.class, 2, 1);
        logger.info("Repeating job scheduled");

        Thread.sleep(5000);
        logger.info("=== Mixed Job Scenario Complete ===");
    }

    /**
     * Get a formatted summary of available scenarios
     */
    public String getScenarioSummary() {
        return """
                Available Demo Scenarios:
                
                1. Basic Job - Schedule and execute a single successful job
                2. Success and Failure - Execute both successful and failing jobs
                3. Repeating Jobs - Execute a job multiple times with intervals
                4. Mixed Jobs - Combination of one-time and repeating jobs with both success and failure cases
                
                Each scenario demonstrates:
                - Job scheduling
                - Job execution tracking
                - Success/failure handling
                - Execution history recording
                """;
    }
}

