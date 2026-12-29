package com.example.bank.adapters;

import com.example.bank.ports.NotificationService;

public class ConsoleNotificationAdapter implements NotificationService {
    @Override
    public void notify(String message) {
        System.out.println(message);
    }
}
