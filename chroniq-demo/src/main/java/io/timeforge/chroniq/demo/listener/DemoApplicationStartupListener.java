package io.timeforge.chroniq.demo.listener;

import io.timeforge.chroniq.demo.util.DemoScenarioRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Startup listener that demonstrates Chroniq functionality when application starts
 */
@Component
public class DemoApplicationStartupListener implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DemoApplicationStartupListener.class);

    private final DemoScenarioRunner demoScenarioRunner;

    public DemoApplicationStartupListener(DemoScenarioRunner demoScenarioRunner) {
        this.demoScenarioRunner = demoScenarioRunner;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("=========================================");
        logger.info("Chroniq Demo Application Started");
        logger.info("=========================================");
        logger.info("Application is ready to process jobs");
        logger.info("");
        logger.info(demoScenarioRunner.getScenarioSummary());
        logger.info("=========================================");
        logger.info("API Documentation: http://localhost:8080/");
        logger.info("H2 Console: http://localhost:8080/h2-console");
        logger.info("=========================================");

        // Optional: Uncomment below to run a demo scenario on startup
        // logger.info("Running initial demo scenario...");
        // demoScenarioRunner.runBasicJobScenario();
    }
}

