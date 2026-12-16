package com.day26.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalizes 3 store configuration settings bound from application-{profile}.properties.
 */
@ConfigurationProperties(prefix = "app.store")
public class AppConfigProperties {

    private String storeName;
    private String environmentTag;
    private int maxBatchLimit;

    public String getStoreName() {
        return storeName;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public String getEnvironmentTag() {
        return environmentTag;
    }

    public void setEnvironmentTag(String environmentTag) {
        this.environmentTag = environmentTag;
    }

    public int getMaxBatchLimit() {
        return maxBatchLimit;
    }

    public void setMaxBatchLimit(int maxBatchLimit) {
        this.maxBatchLimit = maxBatchLimit;
    }
}
