package io.timeforge.chroniq.demo.service;

import io.timeforge.chroniq.core.listener.ChroniqJobListener;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Properties;

/**
 * Service to manage Quartz scheduler configuration and job scheduling
 */
@Service
public class SchedulerService {
    private static final Logger logger = LoggerFactory.getLogger(SchedulerService.class);
    private final Scheduler scheduler;
    private final ChroniqJobListener chroniqJobListener;

    public SchedulerService(ChroniqJobListener chroniqJobListener) throws SchedulerException {
        this.chroniqJobListener = chroniqJobListener;
        this.scheduler = initializeScheduler();
    }

    /**
     * Initialize the Quartz scheduler with Chroniq job listener
     */
    private Scheduler initializeScheduler() throws SchedulerException {
        logger.info("Initializing Quartz Scheduler");

        Properties props = new Properties();
        props.setProperty("org.quartz.scheduler.instanceName", "ChroniqDemoScheduler");
        props.setProperty("org.quartz.threadPool.threadCount", "1");

        SchedulerFactory schedulerFactory = new StdSchedulerFactory(props);
        Scheduler scheduler = schedulerFactory.getScheduler();

        // Register Chroniq job listener to track job executions
        scheduler.getListenerManager().addJobListener(chroniqJobListener);

        logger.info("Scheduler initialized and Chroniq listener registered");
        return scheduler;
    }

    /**
     * Schedule a job to run once
     */
    public void scheduleOneTimeJob(String jobName, String jobGroup, Class<? extends Job> jobClass)
            throws SchedulerException {
        logger.info("Scheduling one-time job: {}", jobName);

        JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(jobName, jobGroup)
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(jobName + "Trigger", jobGroup)
                .startNow()
                .build();

        scheduler.scheduleJob(jobDetail, trigger);
    }

    /**
     * Schedule a repeating job
     */
    public void scheduleRepeatingJob(String jobName, String jobGroup, Class<? extends Job> jobClass,
                                    int repeatCount, int intervalInSeconds) throws SchedulerException {
        logger.info("Scheduling repeating job: {}, interval: {} seconds", jobName, intervalInSeconds);

        JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(jobName, jobGroup)
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(jobName + "Trigger", jobGroup)
                .startNow()
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(intervalInSeconds)
                        .withRepeatCount(repeatCount))
                .build();

        scheduler.scheduleJob(jobDetail, trigger);
    }

    /**
     * Start the scheduler
     */
    public void startScheduler() throws SchedulerException {
        if (!scheduler.isStarted()) {
            logger.info("Starting Quartz Scheduler");
            scheduler.start();
        }
    }

    /**
     * Stop the scheduler
     */
    public void stopScheduler() throws SchedulerException {
        if (scheduler.isStarted()) {
            logger.info("Stopping Quartz Scheduler");
            scheduler.shutdown();
        }
    }

    public Scheduler getScheduler() {
        return scheduler;
    }
}

