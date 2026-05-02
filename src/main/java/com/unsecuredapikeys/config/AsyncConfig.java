package com.unsecuredapikeys.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig implements AsyncConfigurer {

    /**
     * Configure async executor using virtual threads for maximum scalability.
     * Virtual threads are lightweight (Project Loom) and can handle
     * thousands of concurrent tasks without thread pool exhaustion.
     */
    @Bean(name = "taskExecutor")
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("scan-async-");
        executor.setVirtualThreads(true);
        executor.initialize();
        return executor;
    }
}
