package com.lucasdias.nibble.configs;

import java.util.Map;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;

@Configuration
public class AsyncConfig {

    @Bean
    public TaskDecorator mdcTaskDecorator() {
        return task -> {
            Map<String, String> context = MDC.getCopyOfContextMap();

            return () -> {
                if (context != null) {
                    MDC.setContextMap(context);
                }

                try {
                    task.run();
                } finally {
                    MDC.clear();
                }
            };
        };
    }
}
