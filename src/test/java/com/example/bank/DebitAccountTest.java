package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.InsufficientFundsException;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebitAccountTest {

    @Test
    void initialBalanceIsSaved() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void depositIncreasesBalance() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        acc.deposit(500);
        assertEquals(1500.0, acc.getBalance());
    }

    @Test
    void zeroDepositThrowsException() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertThrows(IllegalArgumentException.class, () -> acc.deposit(0));
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void negativeDepositThrowsException() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertThrows(IllegalArgumentException.class, () -> acc.deposit(-100));
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void withdrawDecreasesBalance() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertDoesNotThrow(() -> acc.withdraw(400));
        assertEquals(600.0, acc.getBalance());
    }

    @Test
    void cannotWithdrawMoreThanBalance() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertThrows(InsufficientFundsException.class, () -> acc.withdraw(1500));
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void zeroWithdrawIsForbidden() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertThrows(IllegalArgumentException.class, () -> acc.withdraw(0));
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void negativeWithdrawIsForbidden() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Test", 1000);
        assertThrows(IllegalArgumentException.class, () -> acc.withdraw(-100));
        assertEquals(1000.0, acc.getBalance());
    }
}