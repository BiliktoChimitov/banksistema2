package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankTest {

    @Test
    void addAccountAndFindIt() {
        Bank bank = new Bank();
        BankAccount acc = new DebitAccount(new AccountNumber("1111111111"), "Alice", 1000);
        bank.addAccount(acc);

        BankAccount found = bank.getAccount(new AccountNumber("1111111111"));
        assertNotNull(found);
        assertEquals("Alice", found.getOwner());
    }

    @Test
    void transferBetweenAccounts() {
        Bank bank = new Bank();
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Alice", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Bob", 500);
        bank.addAccount(from);
        bank.addAccount(to);

        // Внимание: метод transfer в Bank тоже принимает AccountNumber
        boolean result = bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 300);

        assertTrue(result);
        assertEquals(700, from.getBalance(), 0.0001);
        assertEquals(800, to.getBalance(), 0.0001);
    }

    @Test
    void transferFailsIfNotEnoughMoney() {
        Bank bank = new Bank();
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Alice", 100);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Bob", 500);
        bank.addAccount(from);
        bank.addAccount(to);

        boolean result = bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 500);

        assertFalse(result);
        assertEquals(100, from.getBalance(), 0.0001);
        assertEquals(500, to.getBalance(), 0.0001);
    }

    @Test
    void transferFailsIfAccountNotFound() {
        Bank bank = new Bank();
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Alice", 1000);
        bank.addAccount(from);

        boolean result = bank.transfer(new AccountNumber("1111111111"), new AccountNumber("9999999999"), 100);

        assertFalse(result);
        assertEquals(1000, from.getBalance(), 0.0001);
    }
}