package io.timeforge.chroniq.demo.config;

import io.timeforge.chroniq.core.listener.ChroniqJobListener;
import io.timeforge.chroniq.storage.ExecutionStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Chroniq demo application
 */
@Configuration
public class ChroniqDemoConfiguration {

    /**
     * Create ChroniqJobListener bean that will track all job executions
     */
    @Bean
    public ChroniqJobListener chroniqJobListener(ExecutionStore executionStore) {
        String s=null;
        return new ChroniqJobListener(executionStore, "ChroniqDemo");
    }
}

