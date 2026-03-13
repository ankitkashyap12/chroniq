package io.timeforge.chroniq.demo;

import io.timeforge.chroniq.autoconfigure.ChroniqAutoConfiguration;
import io.timeforge.chroniq.demo.service.JobExecutionService;
import io.timeforge.chroniq.storage.model.JobExecutionRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Chroniq Demo application
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = ChroniqDemoApplication.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for MockMvc
@Import(ChroniqAutoConfiguration.class)
public class ChroniqDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private JobExecutionService jobExecutionService;

    @Test
    public void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/chroniq-demo/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Chroniq Demo"));
    }

    @Test
    public void testExecutionCountToday() throws Exception {
        // Get today's execution count
        long count = jobExecutionService.getTodayExecutionCount();
        assertFalse(count < 0, "Execution count should not be negative");
    }

    @Test
    public void testExecutionHistoryQuery() throws Exception {
        // Query execution history for today
        LocalDate today = LocalDate.now();
        List<JobExecutionRecord> records = jobExecutionService.getExecutionHistory(today, today);

        assertNotNull(records, "Execution records should not be null");
        assertTrue(records.size() >= 0, "Should handle empty execution list");
    }

    @Test
    public void testExecutionSummaryGeneration() throws Exception {
        LocalDate today = LocalDate.now();
        JobExecutionService.JobExecutionSummary summary =
                jobExecutionService.getExecutionSummary(today, today);

        assertNotNull(summary, "Summary should not be null");
        assertFalse(summary.getTotalExecutions() < 0, "Total executions should be non-negative");
        assertFalse(summary.getSuccessCount() < 0, "Success count should be non-negative");
        assertFalse(summary.getFailureCount() < 0, "Failure count should be non-negative");
        assertTrue(summary.getAvgDurationMs() >= 0, "Average duration should be non-negative");
    }

    @Test
    public void testSchedulerManagement() throws Exception {
        // Test scheduler start endpoint
        mockMvc.perform(post("/chroniq-demo/api/scheduler/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}
