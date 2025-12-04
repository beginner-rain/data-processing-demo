package com.kafa.dataprocessingdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 持久化线程
 */
@Configuration
public class IndexThreadPoolConfig {

    @Bean
    public ExecutorService indexPersistExecutor() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setName("IndexPersistThread");
            t.setDaemon(true);
            return t;
        });
    }
}
