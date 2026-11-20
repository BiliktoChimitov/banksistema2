package com.example.bank;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SavingsAccountTest {

    @Test
    void withdrawAboveMinimum() {
        SavingsAccount acc = new SavingsAccount("S1", "Bob", 10_000, 1_000);
        assertTrue(acc.withdraw(8_500));
        assertEquals(1_500, acc.getBalance(), 0.0001);
    }

    @Test
    void withdrawBelowMinimumFails() {
        SavingsAccount acc = new SavingsAccount("S2", "Bob", 10_000, 1_000);
        acc.withdraw(8_500);
        assertFalse(acc.withdraw(1_000));
        assertEquals(1_500, acc.getBalance(), 0.0001);
    }

    @Test
    void initialBalanceBelowMinimumRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new SavingsAccount("S3", "Bob", 500, 1_000));
    }
}