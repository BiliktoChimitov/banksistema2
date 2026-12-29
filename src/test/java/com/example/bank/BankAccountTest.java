package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountTest {

    @Test
    void accountsWithSameNumberAreEqual() {
        DebitAccount acc1 = new DebitAccount(new AccountNumber("1234567890"), "Ivan", 1000);
        DebitAccount acc2 = new DebitAccount(new AccountNumber("1234567890"), "Petr", 5000);
        assertTrue(acc1.equals(acc2));
    }

    @Test
    void accountsWithDifferentNumbersAreNotEqual() {
        DebitAccount acc1 = new DebitAccount(new AccountNumber("1234567890"), "Ivan", 1000);
        DebitAccount acc2 = new DebitAccount(new AccountNumber("0987654321"), "Ivan", 1000);
        assertFalse(acc1.equals(acc2));
    }

    @Test
    void accountEqualsItself() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Ivan", 1000);
        assertTrue(acc.equals(acc));
    }

    @Test
    void accountDoesNotEqualNull() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1234567890"), "Ivan", 1000);
        assertFalse(acc.equals(null));
    }

    @Test
    void equalAccountsHaveSameHashCode() {
        DebitAccount acc1 = new DebitAccount(new AccountNumber("1234567890"), "Ivan", 1000);
        DebitAccount acc2 = new DebitAccount(new AccountNumber("1234567890"), "Petr", 5000);
        assertEquals(acc1.hashCode(), acc2.hashCode());
    }
}