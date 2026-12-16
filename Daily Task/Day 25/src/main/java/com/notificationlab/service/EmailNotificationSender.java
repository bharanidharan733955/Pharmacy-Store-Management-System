package com.notificationlab.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Primary singleton NotificationSender implementation for Email.
 * Demonstrates full Spring singleton bean lifecycle callbacks.
 */
@Component("emailNotificationSender")
@Primary
public class EmailNotificationSender
        implements NotificationSender, BeanNameAware, InitializingBean, DisposableBean {

    private String beanName;

    public EmailNotificationSender() {
        System.out.println("[LIFECYCLE][Email][SINGLETON] 1. Constructor called (identityHashCode="
                + System.identityHashCode(this) + ")");
    }

    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        System.out.println("[LIFECYCLE][Email][SINGLETON] 2. BeanNameAware.setBeanName -> " + name);
    }

    @PostConstruct
    public void onPostConstruct() {
        System.out.println("[LIFECYCLE][Email][SINGLETON] 3. @PostConstruct executed for bean '" + beanName + "'");
    }

    @Override
    public void afterPropertiesSet() {
        System.out.println("[LIFECYCLE][Email][SINGLETON] 4. InitializingBean.afterPropertiesSet() ready");
    }

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public void send(String recipient, String message) {
        System.out.println("[EMAIL -> " + recipient + "] (instance=" + System.identityHashCode(this) + "): " + message);
    }

    @PreDestroy
    public void onPreDestroy() {
        System.out.println("[LIFECYCLE][Email][SINGLETON] 5. @PreDestroy called before shutdown");
    }

    @Override
    public void destroy() {
        System.out.println("[LIFECYCLE][Email][SINGLETON] 6. DisposableBean.destroy() completed");
    }
}
