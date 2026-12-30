package com.assignment10.solid.after.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConsoleEmailNotifier implements EmailNotifier {
    private final List<String> sentMessages = new ArrayList<>();

    @Override
    public void sendOrderConfirmation(String toEmail, String orderId, double finalAmount) {
        String msg = "Order confirmed: " + orderId + " (total=" + finalAmount + ")";
        sentMessages.add(msg);
    }

    public List<String> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }
}
