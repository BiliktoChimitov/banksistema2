package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.InsufficientFundsException;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditAccountTest {

    @Test
    void canGoNegative() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertDoesNotThrow(() -> acc.withdraw(1500));
        assertEquals(-500.0, acc.getBalance());
    }

    @Test
    void canUseFullCreditLimit() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertDoesNotThrow(() -> acc.withdraw(6000));
        assertEquals(-5000.0, acc.getBalance());
    }

    @Test
    void cannotExceedCreditLimit() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertThrows(InsufficientFundsException.class, () -> acc.withdraw(6001));
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertThrows(InsufficientFundsException.class, () -> acc.withdraw(6001));
        assertEquals(1000.0, acc.getBalance());
    }
}