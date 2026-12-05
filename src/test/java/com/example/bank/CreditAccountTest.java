package com.example.bank;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditAccountTest {

    @Test
    void canGoNegative() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertTrue(acc.withdraw(1500));
        assertEquals(-500.0, acc.getBalance());
    }

    @Test
    void canUseFullCreditLimit() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertTrue(acc.withdraw(6000));
        assertEquals(-5000.0, acc.getBalance());
    }

    @Test
    void cannotExceedCreditLimit() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        assertFalse(acc.withdraw(6001));
        assertEquals(1000.0, acc.getBalance());
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        CreditAccount acc = new CreditAccount(new AccountNumber("1111111111"), "Test", 1000, 5000);
        acc.withdraw(6001);
        assertEquals(1000.0, acc.getBalance());
    }
}