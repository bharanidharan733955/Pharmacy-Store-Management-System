package com.pharmacy.web.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_username", columnList = "username"),
                @Index(name = "idx_audit_action", columnList = "action"),
                @Index(name = "idx_audit_timestamp", columnList = "timestamp")
        }
)
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 30)
    private String role;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(nullable = false, length = 40)
    private String targetType;

    @Column(nullable = false, length = 60)
    private String targetId;

    @Column(nullable = false, length = 1000)
    private String details;

    @Column(nullable = false, length = 30)
    private String timestamp;

    protected AuditLogEntity() {
    }

    public AuditLogEntity(String username, String role, String action, String targetType, String targetId, String details, String timestamp) {
        this.username = username;
        this.role = role;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getAction() {
        return action;
    }

    public String getTargetType() {
        return targetType;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getDetails() {
        return details;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
