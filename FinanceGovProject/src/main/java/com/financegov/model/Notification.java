package com.financegov.model;

import java.time.LocalDateTime;

import com.financegov.enums.NotificationCategory;
import com.financegov.enums.NotificationStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(
    name = "notification",
    indexes = {
        @Index(name = "idx_notification_user", columnList = "user_id"),
        @Index(name = "idx_notification_entity", columnList = "entity_id"),
        @Index(name = "idx_notification_status", columnList = "status")
    }
)
public class Notification {

    // ============================
    // Primary Key
    // ============================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    // ============================
    // Receiver (User)
    // ============================
    @NotNull(message = "UserId (receiver) must not be null")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    // ============================
    // Initiator (Citizen / Business)
    // ============================
    @NotNull(message = "EntityId must not be null")
    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    // ============================
    // Notification Message
    // ============================
    @NotBlank(message = "Message must not be blank")
    @Size(max = 1000, message = "Message length must not exceed 1000 characters")
    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    // ============================
    // Business Category
    // ============================
    @NotNull(message = "Notification category must not be null")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private NotificationCategory category;

    // ============================
    // Notification Status
    // ============================
    @NotNull(message = "Notification status must not be null")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status;

    // ============================
    // Audit Timestamp
    // ============================
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    // ============================
    // Lifecycle Callbacks
    // ============================
    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = NotificationStatus.NEW;
        }
    }

    // ============================
    // Getters and Setters
    // ============================
    public Long getNotificationId() {
        return notificationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationCategory getCategory() {
        return category;
    }

    public void setCategory(NotificationCategory category) {
        this.category = category;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
}