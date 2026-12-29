package com.example.bank.application;

import com.example.bank.ports.AccountRepository;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.Repository;
import com.example.bank.TransferService;

public class TransferApplicationService {

    private final AccountRepository accounts;
    private final TransferService transferService;

    public TransferApplicationService(AccountRepository accounts,
                                      TransferService transferService) {
        this.accounts = accounts;
        this.transferService = transferService;
    }

    public void transfer(AccountNumber fromNumber, AccountNumber toNumber, double amount) {
        BankAccount from = accounts.findById(fromNumber).orElse(null);
        BankAccount to = accounts.findById(toNumber).orElse(null);

        if (from == null) {
            throw new IllegalArgumentException("Account not found: " + fromNumber);
        }
        if (to == null) {
            throw new IllegalArgumentException("Account not found: " + toNumber);
        }

        transferService.transfer(from, to, amount);
    }
}
