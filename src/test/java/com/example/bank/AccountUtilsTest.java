package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountUtilsTest {

    @Test
    void totalBalanceAcceptsListOfBankAccounts() {
        List<BankAccount> accounts = new ArrayList<>();
        accounts.add(new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000));
        accounts.add(new SavingsAccount(new AccountNumber("0000000002"), "Петр", 2000, 500));

        assertEquals(3000.0, AccountUtils.totalBalance(accounts));
    }

    @Test
    void totalBalanceAcceptsListOfDebitAccounts() {
        List<DebitAccount> accounts = new ArrayList<>();
        accounts.add(new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000));
        accounts.add(new DebitAccount(new AccountNumber("0000000002"), "Петр", 1500));

        assertEquals(2500.0, AccountUtils.totalBalance(accounts));
    }

    @Test
    void totalBalanceAcceptsListOfSavingsAccounts() {
        List<SavingsAccount> accounts = new ArrayList<>();
        accounts.add(new SavingsAccount(new AccountNumber("0000000001"), "Иван", 1000, 500));

        assertEquals(1000.0, AccountUtils.totalBalance(accounts));
    }

    @Test
    void totalBalanceAcceptsListOfCreditAccounts() {
        List<CreditAccount> accounts = new ArrayList<>();
        accounts.add(new CreditAccount(new AccountNumber("0000000001"), "Иван", 0, 5000));

        assertEquals(0.0, AccountUtils.totalBalance(accounts));
    }
}
