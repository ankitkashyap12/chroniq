
package io.timeforge.chroniq.autoconfigure;

import io.timeforge.chroniq.storage.*;
import io.timeforge.chroniq.core.listener.ChroniqJobListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.*;
import javax.sql.DataSource;

@Configuration
public class ChroniqAutoConfiguration {

    @Bean
    @ConditionalOnBean(DataSource.class)
    public ExecutionStore jdbcStore(DataSource ds) {
        return new JdbcExecutionStore(ds, true);
    }
}
