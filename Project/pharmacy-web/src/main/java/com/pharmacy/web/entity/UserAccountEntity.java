package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
public class UserAccountEntity {

    @Id
    @Column(length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 30)
    private String role;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 500)
    private String permissionsCsv;

    protected UserAccountEntity() {
    }

    public UserAccountEntity(String username, String passwordHash, String role, String fullName, Set<String> permissions) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
        this.permissionsCsv = String.join(",", permissions);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public Set<String> getPermissions() {
        if (permissionsCsv == null || permissionsCsv.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(permissionsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
