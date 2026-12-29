package com.example.bank.application;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.Repository;

import com.example.bank.ports.AccountRepository;
import java.util.Optional;

public class AccountService {

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public void open(BankAccount account) {
        accounts.save(account);
    }

    public Optional<BankAccount> find(AccountNumber number) {
        return accounts.findById(number);
    }

    public boolean close(AccountNumber number) {
        return accounts.deleteById(number);
    }
}
