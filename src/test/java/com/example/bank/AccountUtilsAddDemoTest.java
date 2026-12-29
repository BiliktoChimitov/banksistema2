package com.example.bank;

import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountUtilsAddDemoTest {

    @Test
    void addsDemoAccountsToListOfDebitAccounts() {
        List<DebitAccount> target = new ArrayList<>();

        AccountUtils.addDemoDebitAccounts(target);

        assertEquals(2, target.size());
    }

    @Test
    void addsDemoAccountsToListOfBankAccounts() {
        List<BankAccount> target = new ArrayList<>();

        AccountUtils.addDemoDebitAccounts(target);

        assertEquals(2, target.size());
        assertTrue(target.get(0) instanceof DebitAccount);
    }

    @Test
    void addsDemoAccountsToListOfObjects() {
        List<Object> target = new ArrayList<>();

        AccountUtils.addDemoDebitAccounts(target);

        assertEquals(2, target.size());
        // Компилятор гарантирует только Object при чтении из List<? super DebitAccount>
        Object value = target.get(0);
        assertTrue(value instanceof DebitAccount);
    }
}
