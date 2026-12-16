package com.notificationlab;

import com.notificationlab.service.EmailNotificationSender;
import com.notificationlab.service.NotificationCoordinator;
import com.notificationlab.service.NotificationSender;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class NotificationLabApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(NotificationLabApplication.class, args);
        // Explicitly close context so @PreDestroy and DisposableBean.destroy() lifecycle logs are printed
        context.close();
    }

    @Bean
    public CommandLineRunner demoRunner(
            ConfigurableApplicationContext context,
            NotificationCoordinator coordinator
    ) {
        return args -> {
            System.out.println("\n=== 1. Constructor Injection (@Primary vs @Qualifier) ===");
            coordinator.notifyOrderConfirmation("alice@pharmacy.local", "+91-9876543210", "ORD-2026-01");

            System.out.println("\n=== 2. Singleton vs Prototype Scope (Identity Hash Codes) ===");
            NotificationSender emailBean1 = context.getBean(EmailNotificationSender.class);
            NotificationSender emailBean2 = context.getBean(EmailNotificationSender.class);
            int emailHash1 = System.identityHashCode(emailBean1);
            int emailHash2 = System.identityHashCode(emailBean2);
            System.out.println("Singleton Email #1 identityHashCode = " + emailHash1);
            System.out.println("Singleton Email #2 identityHashCode = " + emailHash2);
            System.out.println("Same singleton instance? " + (emailBean1 == emailBean2));

            NotificationSender smsBean1 = context.getBean("smsNotificationSender", NotificationSender.class);
            NotificationSender smsBean2 = context.getBean("smsNotificationSender", NotificationSender.class);
            int smsHash1 = System.identityHashCode(smsBean1);
            int smsHash2 = System.identityHashCode(smsBean2);
            System.out.println("Prototype SMS #1   identityHashCode = " + smsHash1);
            System.out.println("Prototype SMS #2   identityHashCode = " + smsHash2);
            System.out.println("Same prototype instance? " + (smsBean1 == smsBean2));
            System.out.println();
        };
    }
}
