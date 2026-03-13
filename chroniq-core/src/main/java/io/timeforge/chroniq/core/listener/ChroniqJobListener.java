package io.timeforge.chroniq.core.listener;

import io.timeforge.chroniq.storage.model.JobExecutionRecord;
import io.timeforge.chroniq.storage.ExecutionStore;
import org.quartz.*;
import org.quartz.listeners.JobListenerSupport;

import java.time.Instant;

public class ChroniqJobListener extends JobListenerSupport {

    private final ExecutionStore store;
    private final String serviceName;

    public ChroniqJobListener(ExecutionStore store, String serviceName) {
        this.store = store;
        this.serviceName = serviceName;
    }

    @Override
    public String getName() {
        return "ChroniqJobListener";
    }

    @Override
    public void jobWasExecuted(JobExecutionContext context, JobExecutionException exception) {

        JobExecutionRecord record = new JobExecutionRecord();
        record.setServiceName(serviceName);
        record.setInstanceId(context.getScheduler().toString());
        record.setJobName(context.getJobDetail().getKey().getName());
        record.setJobGroup(context.getJobDetail().getKey().getGroup());
        record.setStartTime(context.getFireTime().toInstant());
        record.setEndTime(Instant.now());
        record.setDurationMs(context.getJobRunTime());

        if (exception != null) {
            record.setStatus("FAILED");
            record.setErrorMessage(exception.getMessage());
        } else {
            record.setStatus("SUCCESS");
        }

        store.save(record);
    }
}
