package com.day38.jwt.service;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RefreshTokenStore {

    private final Set<String> activeTokens = ConcurrentHashMap.newKeySet();

    public void store(String token) {
        activeTokens.add(token);
    }

    public boolean isActive(String token) {
        return activeTokens.contains(token);
    }

    public void revoke(String token) {
        activeTokens.remove(token);
    }
}
