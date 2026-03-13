package io.timeforge.chroniq.demo.job;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sample Quartz job that runs successfully
 */
public class SampleJob implements Job {
    private static final Logger logger = LoggerFactory.getLogger(SampleJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        logger.info("Sample Job executing - Job Name: {}, Group: {}",
                context.getJobDetail().getKey().getName(),
                context.getJobDetail().getKey().getGroup());

        // Simulate job work
        try {
            Thread.sleep(500);
            logger.info("Sample Job completed successfully");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JobExecutionException("Sample job interrupted", e);
        }
    }
}

