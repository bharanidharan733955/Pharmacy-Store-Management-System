package com.day26;

import com.day26.config.AppConfigProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@SpringBootApplication
@EnableConfigurationProperties(AppConfigProperties.class)
public class Day26Application {

    public static void main(String[] args) {
        SpringApplication.run(Day26Application.class, args);
    }

    @Bean
    public CommandLineRunner startupLogger(AppConfigProperties props, Environment env) {
        return args -> {
            System.out.println("=== Active Profiles: " + Arrays.toString(env.getActiveProfiles()) + " ===");
            System.out.println("app.store.storeName      = " + props.getStoreName());
            System.out.println("app.store.environmentTag = " + props.getEnvironmentTag());
            System.out.println("app.store.maxBatchLimit  = " + props.getMaxBatchLimit());
        };
    }
}
