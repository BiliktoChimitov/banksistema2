package com.example.bank.application;

import com.example.bank.ports.AccountRepository;

import com.example.bank.BlockedAccountRegistry;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;

public class BankReportService {

    private final AccountRepository accounts;
    private final BlockedAccountRegistry blockedAccounts;

    public BankReportService(AccountRepository accounts,
                             BlockedAccountRegistry blockedAccounts) {
        this.accounts = accounts;
        this.blockedAccounts = blockedAccounts;
    }

    public List<BankAccount> sortedAccounts(Comparator<? super BankAccount> comparator) {
        List<BankAccount> result = new ArrayList<>(accounts.findAll());
        result.sort(comparator);
        return result;
    }

    public List<BankAccount> findRichAccounts(double minBalance) {
        return accounts.findAll().stream()
                .filter(account -> account.getBalance() >= minBalance)
                .toList();
    }

    public List<BankAccount> findDebitAccounts() {
        return accounts.findAll().stream()
                .filter(account -> account instanceof DebitAccount)
                .toList();
    }

    public List<BankAccount> findAccountsByOwner(String owner) {
        return accounts.findAll().stream()
                .filter(account -> Objects.equals(account.getOwner(), owner))
                .toList();
    }

    public List<AccountSummary> getAccountSummaries() {
        return accounts.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    private AccountSummary toSummary(BankAccount account) {
        return new AccountSummary(
                account.getId(),
                account.getClass().getSimpleName(),
                account.getBalance());
    }

    public List<BankAccount> richestFirst() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparingDouble(BankAccount::getBalance).reversed())
                .toList();
    }

    public List<BankAccount> sortedByNumber() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing((BankAccount a) -> a.getId().value()))
                .toList();
    }

    public List<BankAccount> sortedByTypeThenBalance() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing((BankAccount a) -> a.getClass().getSimpleName())
                        .thenComparingDouble(BankAccount::getBalance))
                .toList();
    }

    public List<BankAccount> sortedByOwnerThenNumber() {
        return accounts.findAll().stream()
                .sorted(Comparator.comparing((BankAccount a) -> a.getOwner())
                        .thenComparing(a -> a.getId().value()))
                .toList();
    }

    public boolean hasBlockedAccounts() {
        return accounts.findAll().stream()
                .anyMatch(account -> blockedAccounts.isBlocked(account.getId()));
    }

    public boolean allAccountsPositive() {
        return accounts.findAll().stream()
                .allMatch(account -> account.getBalance() > 0);
    }

    public boolean noCreditAccounts() {
        return accounts.findAll().stream()
                .noneMatch(account -> account instanceof CreditAccount);
    }

    public Optional<BankAccount> findFirstRichAccount(double minBalance) {
        return accounts.findAll().stream()
                .filter(account -> account.getBalance() >= minBalance)
                .findFirst();
    }

    public double totalBalance() {
        return accounts.findAll().stream()
                .mapToDouble(BankAccount::getBalance)
                .sum();
    }

    public OptionalDouble averageBalance() {
        return accounts.findAll().stream()
                .mapToDouble(BankAccount::getBalance)
                .average();
    }

    public Optional<BankAccount> richestAccount() {
        return accounts.findAll().stream()
                .max(Comparator.comparingDouble(BankAccount::getBalance));
    }
}
