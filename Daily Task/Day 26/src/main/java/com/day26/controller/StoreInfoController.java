package com.day26.controller;

import com.day26.config.AppConfigProperties;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/store")
public class StoreInfoController {

    private final AppConfigProperties properties;
    private final Environment environment;

    public StoreInfoController(AppConfigProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    @GetMapping("/config")
    public Map<String, Object> getStoreConfig() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("activeProfiles", environment.getActiveProfiles());
        response.put("storeName", properties.getStoreName());
        response.put("environmentTag", properties.getEnvironmentTag());
        response.put("maxBatchLimit", properties.getMaxBatchLimit());
        return response;
    }
}
