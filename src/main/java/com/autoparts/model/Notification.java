package com.autoparts.model;

import java.time.LocalDateTime;

public class Notification {
    public enum Type { INFO, WARNING, ALERT, SUCCESS }

    private int id;
    private String title, message;
    private Type type;
    private boolean isRead;
    private LocalDateTime createdAt;

    public Notification() {}
    public Notification(String title, String message, Type type) {
        this.title = title; this.message = message; this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}