package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.InsufficientFundsException;
import com.example.bank.domain.SavingsAccount;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SavingsAccountTest {

    @Test
    void canWithdrawIfMinimumBalanceRemains() {
        SavingsAccount acc = new SavingsAccount(new AccountNumber("1234567890"), "Test", 1000, 500);
        assertDoesNotThrow(() -> acc.withdraw(400)); // 1000 - 400 = 600 (больше 500)
        assertEquals(600.0, acc.getBalance());
    }

    @Test
    void cannotDropBelowMinimumBalance() {
        SavingsAccount acc = new SavingsAccount(new AccountNumber("1234567890"), "Test", 1000, 500);
        assertThrows(InsufficientFundsException.class, () -> acc.withdraw(600)); // 1000 - 600 = 400 (меньше 500)
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        SavingsAccount acc = new SavingsAccount(new AccountNumber("1234567890"), "Test", 1000, 500);
        assertThrows(InsufficientFundsException.class, () -> acc.withdraw(600));
        assertEquals(1000.0, acc.getBalance());
    }
}