
package io.timeforge.chroniq.storage;

import io.timeforge.chroniq.storage.model.JobExecutionRecord;
import java.time.Instant;
import java.util.List;

public interface ExecutionStore {
    void save(JobExecutionRecord record);
    long countToday();
    List<JobExecutionRecord> findBetween(Instant from, Instant to);
}
