package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountUtilsCopyTest {

    @Test
    void copiesDebitAccountsToBankAccounts() {
        List<DebitAccount> source = new ArrayList<>();
        source.add(new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000));
        source.add(new DebitAccount(new AccountNumber("0000000002"), "Петр", 2000));
        List<BankAccount> target = new ArrayList<>();

        AccountUtils.copy(source, target);

        assertEquals(2, target.size());
        assertEquals(source, target);
    }

    @Test
    void copiesDebitAccountsToObjects() {
        List<DebitAccount> source = new ArrayList<>();
        source.add(new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000));
        List<Object> target = new ArrayList<>();

        AccountUtils.copy(source, target);

        assertEquals(1, target.size());
    }

    @Test
    void copiesBankAccountsToBankAccounts() {
        List<BankAccount> source = new ArrayList<>();
        source.add(new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000));
        source.add(new SavingsAccount(new AccountNumber("0000000002"), "Петр", 2000, 500));
        List<BankAccount> target = new ArrayList<>();

        AccountUtils.copy(source, target);

        assertEquals(source, target);
    }

    @Test
    void preservesElementOrder() {
        List<DebitAccount> source = new ArrayList<>();
        DebitAccount first = new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000);
        DebitAccount second = new DebitAccount(new AccountNumber("0000000002"), "Петр", 2000);
        source.add(first);
        source.add(second);
        List<BankAccount> target = new ArrayList<>();

        AccountUtils.copy(source, target);

        assertEquals(first, target.get(0));
        assertEquals(second, target.get(1));
    }
}
