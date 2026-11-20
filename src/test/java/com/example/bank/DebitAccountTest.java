package com.example.bank;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebitAccountTest {

    @Test
    void depositIncreasesBalance() {
        DebitAccount acc = new DebitAccount("D1", "Alice", 1000);
        acc.deposit(500);
        assertEquals(1500, acc.getBalance(), 0.0001);
    }

    @Test
    void depositZeroDoesNothing() {
        DebitAccount acc = new DebitAccount("D2", "Alice", 1000);
        acc.deposit(0);
        assertEquals(1000, acc.getBalance(), 0.0001);
    }

    @Test
    void withdrawSuccess() {
        DebitAccount acc = new DebitAccount("D3", "Alice", 10_000);
        assertTrue(acc.withdraw(8_000));
        assertEquals(2_000, acc.getBalance(), 0.0001);
    }

    @Test
    void withdrawFailsWhenNotEnoughMoney() {
        DebitAccount acc = new DebitAccount("D4", "Alice", 2_000);
        assertFalse(acc.withdraw(3_000));
        assertEquals(2_000, acc.getBalance(), 0.0001);
    }

    @Test
    void negativeInitialBalanceRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new DebitAccount("D5", "Alice", -1));
    }
}