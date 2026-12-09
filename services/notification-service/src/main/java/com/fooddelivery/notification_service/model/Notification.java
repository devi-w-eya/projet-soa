package com.fooddelivery.notification_service.model;

import java.time.LocalDateTime;

public class Notification {

    public enum Channel {
        EMAIL, SMS, PUSH
    }

    public enum Status {
        SENT, FAILED
    }

    private String id;
    private String recipientId;
    private Channel channel;
    private String message;
    private Status status;
    private LocalDateTime sentAt;

    public Notification() {
    }

    public Notification(String id, String recipientId, Channel channel, String message,
                         Status status, LocalDateTime sentAt) {
        this.id = id;
        this.recipientId = recipientId;
        this.channel = channel;
        this.message = message;
        this.status = status;
        this.sentAt = sentAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public Channel getChannel() {
        return channel;
    }

    public void setChannel(Channel channel) {
        this.channel = channel;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
