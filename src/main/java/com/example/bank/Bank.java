package com.example.bank;

import java.util.HashMap;
import java.util.Map;

public class Bank {

    private final Map<String, BankAccount> accounts = new HashMap<>();

    public void addAccount(BankAccount account) {
        accounts.put(account.getNumber(), account);
    }

    public BankAccount getAccount(String number) {
        return accounts.get(number);
    }

    public boolean transfer(String fromNumber, String toNumber, double amount) {
        BankAccount from = getAccount(fromNumber);
        BankAccount to = getAccount(toNumber);

        if (from == null || to == null) {
            return false;
        }

        if (!from.withdraw(amount)) {
            return false;
        }

        to.deposit(amount);
        return true;
    }
}