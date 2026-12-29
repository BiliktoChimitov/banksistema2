package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

public class DefaultAccountFactory implements AccountFactory {

    @Override
    public BankAccount create(AccountType type, AccountNumber number, String owner, double balance) {
        return switch (type) {
            case DEBIT -> new DebitAccount(number, owner, balance);
            case SAVINGS -> new SavingsAccount(number, owner, balance, 1000);
            case CREDIT -> new CreditAccount(number, owner, balance, 50_000);
        };
    }
}
