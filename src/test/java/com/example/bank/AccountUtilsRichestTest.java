package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccountUtilsRichestTest {

    @Test
    void keepsConcreteTypeOfResult() {
        List<DebitAccount> values = new ArrayList<>();
        DebitAccount poor = new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000);
        DebitAccount rich = new DebitAccount(new AccountNumber("0000000002"), "Петр", 5000);
        values.add(poor);
        values.add(rich);

        DebitAccount richest = AccountUtils.richest(values);

        assertSame(rich, richest);
    }

    @Test
    void returnsTheOnlyAccount() {
        List<BankAccount> values = new ArrayList<>();
        BankAccount only = new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000);
        values.add(only);

        assertSame(only, AccountUtils.richest(values));
    }

    @Test
    void emptyListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> AccountUtils.richest(new ArrayList<BankAccount>()));
    }

    @Test
    void keepsFirstAccountWhenBalancesAreEqual() {
        List<BankAccount> values = new ArrayList<>();
        BankAccount first = new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000);
        BankAccount second = new DebitAccount(new AccountNumber("0000000002"), "Петр", 1000);
        values.add(first);
        values.add(second);

        assertSame(first, AccountUtils.richest(values));
    }
}
