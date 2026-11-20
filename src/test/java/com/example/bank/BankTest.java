package com.example.bank;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankTest {

    @Test
    void addAccountAndFindIt() {
        Bank bank = new Bank();
        BankAccount acc = new DebitAccount("D1", "Alice", 1000);
        bank.addAccount(acc);

        BankAccount found = bank.getAccount("D1");
        assertNotNull(found);
        assertEquals("Alice", found.getOwner());
    }

    @Test
    void transferBetweenAccounts() {
        Bank bank = new Bank();
        BankAccount from = new DebitAccount("D1", "Alice", 1000);
        BankAccount to = new DebitAccount("D2", "Bob", 500);
        bank.addAccount(from);
        bank.addAccount(to);

        boolean result = bank.transfer("D1", "D2", 300);

        assertTrue(result);
        assertEquals(700, from.getBalance(), 0.0001);
        assertEquals(800, to.getBalance(), 0.0001);
    }

    @Test
    void transferFailsIfNotEnoughMoney() {
        Bank bank = new Bank();
        BankAccount from = new DebitAccount("D1", "Alice", 100);
        BankAccount to = new DebitAccount("D2", "Bob", 500);
        bank.addAccount(from);
        bank.addAccount(to);

        boolean result = bank.transfer("D1", "D2", 500);

        assertFalse(result);
        assertEquals(100, from.getBalance(), 0.0001);
        assertEquals(500, to.getBalance(), 0.0001);
    }

    @Test
    void transferFailsIfAccountNotFound() {
        Bank bank = new Bank();
        BankAccount from = new DebitAccount("D1", "Alice", 1000);
        bank.addAccount(from);

        boolean result = bank.transfer("D1", "UNKNOWN", 100);

        assertFalse(result);
        assertEquals(1000, from.getBalance(), 0.0001);
    }
}