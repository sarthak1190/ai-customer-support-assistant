package com.sarthak.aiassistant.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(name = "user_id", length = 80)
    private String userId;

    @Column(name = "conversation_id", length = 36)
    private String conversationId;

    @Column(name = "request_id", length = 80)
    private String requestId;

    @Lob
    @Column(name = "details", columnDefinition = "LONGTEXT")
    private String details;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AuditLog(String eventType, String userId, String conversationId, String requestId, String details) {
        this.eventType = eventType;
        this.userId = userId;
        this.conversationId = conversationId;
        this.requestId = requestId;
        this.details = details;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
