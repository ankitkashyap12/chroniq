
package io.timeforge.chroniq.ui;

import io.timeforge.chroniq.storage.ExecutionStore;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chroniq-ui/api")
public class DashboardController {

    private final ExecutionStore store;

    public DashboardController(ExecutionStore store) {
        this.store = store;
    }

    @GetMapping("/today-count")
    public long todayCount() {
        return store.countToday();
    }
}
