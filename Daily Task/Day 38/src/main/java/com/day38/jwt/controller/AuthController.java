package com.day38.jwt.controller;

import com.day38.jwt.service.JwtService;
import com.day38.jwt.service.RefreshTokenStore;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtService jwtService;
    private final RefreshTokenStore refreshTokenStore;

    public AuthController(JwtService jwtService, RefreshTokenStore refreshTokenStore) {
        this.jwtService = jwtService;
        this.refreshTokenStore = refreshTokenStore;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        // Test credentials only
        String role;
        if ("admin".equals(username) && "admin123".equals(password)) {
            role = "ADMIN";
        } else if ("user".equals(username) && "user123".equals(password)) {
            role = "USER";
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }

        String accessToken = jwtService.generateAccessToken(username, role);
        String refreshToken = jwtService.generateRefreshToken(username, role);
        refreshTokenStore.store(refreshToken);

        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "expiresInSeconds", jwtService.getAccessExpirationMs() / 1000
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || !refreshTokenStore.isActive(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token missing, revoked, or unknown"));
        }

        try {
            Claims claims = jwtService.parseAndValidate(refreshToken);
            if (!"refresh".equals(claims.get("type", String.class))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Provided token is not a refresh token"));
            }

            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            String newAccessToken = jwtService.generateAccessToken(username, role);

            return ResponseEntity.ok(Map.of(
                    "accessToken", newAccessToken,
                    "expiresInSeconds", jwtService.getAccessExpirationMs() / 1000
            ));
        } catch (JwtException | IllegalArgumentException ex) {
            refreshTokenStore.revoke(refreshToken);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired refresh token"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken != null) {
            refreshTokenStore.revoke(refreshToken);
        }
        return ResponseEntity.ok(Map.of("message", "Logged out; refresh token revoked"));
    }
}
