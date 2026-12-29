package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.InsufficientFundsException;

import java.util.HashMap;
import java.util.Map;

public class Bank {
    private final Map<AccountNumber, BankAccount> accounts = new HashMap<>();

    public void addAccount(BankAccount account) {
        accounts.put(account.getNumber(), account);
    }

    public BankAccount getAccount(AccountNumber number) {
        return accounts.get(number);
    }

    public boolean transfer(AccountNumber from, AccountNumber to, double amount) {
        BankAccount fromAcc = getAccount(from);
        BankAccount toAcc = getAccount(to);

        if (fromAcc == null || toAcc == null) return false;
        try {
            fromAcc.withdraw(amount);
        } catch (InsufficientFundsException e) {
            return false;
        }

        toAcc.deposit(amount);
        return true;
    }
}