package com.assignment9.logging.service;

import com.assignment9.logging.dto.OrderRequest;
import com.assignment9.logging.exception.ServiceFailureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public Map<String, Object> createOrder(OrderRequest request) {
        if ("FAIL-SKU".equalsIgnoreCase(request.sku())) {
            throw new ServiceFailureException("Downstream inventory service unavailable for SKU=" + request.sku());
        }

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        // Sanitized log: omit customerEmail (PII); log only operational identifiers
        log.info("event=order_created orderId={} sku={} quantity={}", orderId, request.sku(), request.quantity());

        return Map.of(
                "orderId", orderId,
                "sku", request.sku(),
                "quantity", request.quantity(),
                "status", "CONFIRMED"
        );
    }
}
