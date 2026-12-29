package com.example.bank;

import com.example.bank.ports.NotificationService;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoggingNotificationDecoratorTest {

    @Test
    void logsMessageAndPassesItToDelegate() {
        List<String> delivered = new ArrayList<>();
        NotificationService notification = new LoggingNotificationDecorator(delivered::add);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(output, true));
        try {
            notification.notify("Transfer 100.0 completed");
        } finally {
            System.setOut(original);
        }

        assertEquals("[LOG] Transfer 100.0 completed", output.toString().trim());
        assertEquals(List.of("Transfer 100.0 completed"), delivered);
    }
}
