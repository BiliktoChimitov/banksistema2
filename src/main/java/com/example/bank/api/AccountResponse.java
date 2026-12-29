package com.example.bank.api;

import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

public record AccountResponse(
        String number,
        String type,
        String owner,
        double balance) {

    public static AccountResponse fromDomain(BankAccount account) {
        return new AccountResponse(
                account.getNumber().value(),
                typeOf(account),
                account.getOwner(),
                account.getBalance());
    }

    private static String typeOf(BankAccount account) {
        if (account instanceof DebitAccount) {
            return "DEBIT";
        }
        if (account instanceof SavingsAccount) {
            return "SAVINGS";
        }
        if (account instanceof CreditAccount) {
            return "CREDIT";
        }
        return account.getClass().getSimpleName();
    }
}
