package io.timeforge.chroniq.demo.job;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sample Quartz job that fails
 */
public class FailingJob implements Job {
    private static final Logger logger = LoggerFactory.getLogger(FailingJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        logger.info("Failing Job executing - simulating failure");
        throw new JobExecutionException("Simulated job failure for testing");
    }
}

