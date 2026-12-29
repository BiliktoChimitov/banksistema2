package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;

public interface AccountFactory {
    BankAccount create(AccountType type, AccountNumber number, String owner, double initialBalance);
}
