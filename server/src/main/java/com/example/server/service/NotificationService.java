package com.example.server.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final NotificationSocketHandler notificationSocketHandler;

    public NotificationService(NotificationSocketHandler notificationSocketHandler) {
        this.notificationSocketHandler = notificationSocketHandler;
    }

    public void notifyAll(String message) {
        notificationSocketHandler.broadcast(message);
    }
}
