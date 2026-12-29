package com.example.bank;

import com.example.bank.application.AccountSummary;
import com.example.bank.application.BankReportService;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

import com.example.bank.adapters.InMemoryAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BankReportServiceTest {

    private InMemoryAccountRepository repository;
    private BlockedAccountRegistry blockedAccounts;
    private BankReportService report;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAccountRepository();
        blockedAccounts = new BlockedAccountRegistry();
        report = new BankReportService(repository, blockedAccounts);
    }

    private BankAccount open(String number, String owner, double balance, boolean credit) {
        BankAccount account = credit
                ? new CreditAccount(new AccountNumber(number), owner, 0, balance)
                : new DebitAccount(new AccountNumber(number), owner, balance);
        repository.save(account);
        return account;
    }

    @Test
    void sortsByBalanceAscending() {
        BankAccount rich = open("1111111111", "A", 5000, false);
        BankAccount poor = open("2222222222", "B", 1000, false);

        List<BankAccount> sorted = report.sortedAccounts(
                Comparator.comparingDouble(BankAccount::getBalance));

        assertEquals(List.of(poor, rich), sorted);
    }

    @Test
    void sortsByBalanceDescending() {
        BankAccount rich = open("1111111111", "A", 5000, false);
        BankAccount poor = open("2222222222", "B", 1000, false);

        List<BankAccount> sorted = report.sortedAccounts(
                Comparator.comparingDouble(BankAccount::getBalance).reversed());

        assertEquals(List.of(rich, poor), sorted);
    }

    @Test
    void sortsByAccountNumber() {
        BankAccount second = open("2222222222", "B", 1000, false);
        BankAccount first = open("1111111111", "A", 5000, false);

        List<BankAccount> sorted = report.sortedAccounts(
                Comparator.comparing((BankAccount a) -> a.getId().value()));

        assertEquals(List.of(first, second), sorted);
    }

    @Test
    void sortsByTypeThenBalance() {
        BankAccount savings = open("4444444444", "D", 2000, false);
        BankAccount debitHigh = open("2222222222", "B", 1000, false);
        BankAccount debitLow = open("3333333333", "C", 500, false);
        BankAccount credit = open("1111111111", "A", 1000, true);

        List<BankAccount> sorted = report.sortedAccounts(
                Comparator.comparing((BankAccount a) -> a.getClass().getSimpleName())
                        .thenComparingDouble(BankAccount::getBalance));

        assertEquals(List.of(credit, debitLow, debitHigh, savings), sorted);
    }

    @Test
    void sortingDoesNotChangeRepositoryOrder() {
        open("3333333333", "C", 3000, false);
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 2000, false);
        List<BankAccount> before = repository.findAll();

        report.sortedAccounts(Comparator.comparingDouble(BankAccount::getBalance));

        assertEquals(before, repository.findAll());
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void findRichAccountsReturnsNoMatches() {
        open("1111111111", "A", 500, false);

        assertTrue(report.findRichAccounts(1000).isEmpty());
    }

    @Test
    void findRichAccountsReturnsOneMatch() {
        open("1111111111", "A", 500, false);
        BankAccount rich = open("2222222222", "B", 1500, false);

        assertEquals(List.of(rich), report.findRichAccounts(1000));
    }

    @Test
    void findRichAccountsReturnsSeveralMatches() {
        BankAccount first = open("1111111111", "A", 3000, false);
        BankAccount second = open("2222222222", "B", 2000, false);
        open("3333333333", "C", 500, false);

        List<BankAccount> found = report.findRichAccounts(1000);

        assertEquals(2, found.size());
        assertTrue(found.containsAll(List.of(first, second)));
    }

    @Test
    void findRichAccountsDoesNotChangeRepository() {
        open("1111111111", "A", 3000, false);
        List<BankAccount> before = repository.findAll();

        report.findRichAccounts(0);

        assertEquals(before, repository.findAll());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findDebitAccountsReturnsOnlyDebitAccounts() {
        BankAccount debit = open("1111111111", "A", 1000, false);
        repository.save(new SavingsAccount(new AccountNumber("2222222222"), "B", 2000, 500));
        repository.save(new CreditAccount(new AccountNumber("3333333333"), "C", 0, 5000));

        assertEquals(List.of(debit), report.findDebitAccounts());
    }

    @Test
    void findAccountsByOwnerFiltersByOwner() {
        BankAccount first = open("1111111111", "Иван", 1000, false);
        open("2222222222", "Петр", 1000, false);

        assertEquals(List.of(first), report.findAccountsByOwner("Иван"));
        assertTrue(report.findAccountsByOwner("Нет такого").isEmpty());
    }

    @Test
    void streamFiltersWorkOnEmptyRepository() {
        assertTrue(report.findRichAccounts(0).isEmpty());
        assertTrue(report.findDebitAccounts().isEmpty());
        assertTrue(report.findAccountsByOwner("Иван").isEmpty());
    }

    @Test
    void getAccountSummariesConvertsTypeAndBalance() {
        BankAccount debit = open("1111111111", "Иван", 1000, false);
        BankAccount savings = new SavingsAccount(new AccountNumber("2222222222"), "Петр", 2000, 500);
        repository.save(savings);
        List<BankAccount> before = repository.findAll();

        List<AccountSummary> summaries = report.getAccountSummaries();

        assertEquals(2, summaries.size());
        assertTrue(summaries.contains(new AccountSummary(debit.getId(), "DebitAccount", 1000)));
        assertTrue(summaries.contains(new AccountSummary(savings.getId(), "SavingsAccount", 2000)));
        assertEquals(before, repository.findAll());
    }

    @Test
    void getAccountSummariesIsEmptyForEmptyRepository() {
        assertTrue(report.getAccountSummaries().isEmpty());
    }

    @Test
    void richestFirstSortsByBalanceDescending() {
        BankAccount rich = open("1111111111", "A", 5000, false);
        BankAccount middle = open("2222222222", "B", 3000, false);
        BankAccount poor = open("3333333333", "C", 1000, false);

        assertEquals(List.of(rich, middle, poor), report.richestFirst());
    }

    @Test
    void sortedByNumberUsesAccountNumber() {
        open("3333333333", "C", 1000, false);
        open("1111111111", "A", 5000, false);
        open("2222222222", "B", 3000, false);

        List<String> numbers = report.sortedByNumber().stream()
                .map(a -> a.getId().value())
                .toList();

        assertEquals(List.of("1111111111", "2222222222", "3333333333"), numbers);
    }

    @Test
    void sortedByTypeThenBalanceKeepsTypeGroups() {
        BankAccount credit = open("1111111111", "A", 1000, true);
        BankAccount debitHigh = open("2222222222", "B", 2000, false);
        BankAccount debitLow = open("3333333333", "C", 1000, false);

        List<BankAccount> sorted = report.sortedByTypeThenBalance();

        assertEquals(List.of(credit, debitLow, debitHigh), sorted);
    }

    @Test
    void sortedByOwnerThenNumberUsesBothKeys() {
        BankAccount ivanSecond = open("2222222222", "Иван", 1000, false);
        BankAccount ivanFirst = open("1111111111", "Иван", 1000, false);
        BankAccount petr = open("0000000001", "Петр", 1000, false);

        List<BankAccount> sorted = report.sortedByOwnerThenNumber();

        assertEquals(List.of(ivanFirst, ivanSecond, petr), sorted);
    }

    @Test
    void streamSortingDoesNotChangeRepository() {
        open("1111111111", "A", 5000, false);
        open("2222222222", "B", 1000, false);
        List<BankAccount> before = repository.findAll();

        report.richestFirst();
        report.sortedByNumber();
        report.sortedByTypeThenBalance();
        report.sortedByOwnerThenNumber();

        assertEquals(before, repository.findAll());
    }

    @Test
    void hasBlockedAccountsIsFalseWhenNobodyIsBlocked() {
        open("1111111111", "A", 1000, false);

        assertFalse(report.hasBlockedAccounts());
    }

    @Test
    void hasBlockedAccountsIsTrueWhenAccountIsBlocked() {
        BankAccount account = open("1111111111", "A", 1000, false);
        blockedAccounts.block(account.getNumber());

        assertTrue(report.hasBlockedAccounts());
    }

    @Test
    void allAccountsPositiveChecksEveryBalance() {
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 1, false);

        assertTrue(report.allAccountsPositive());

        open("3333333333", "C", 0, true);
        assertFalse(report.allAccountsPositive());
    }

    @Test
    void noCreditAccountsUsesNoneMatch() {
        open("1111111111", "A", 1000, false);
        repository.save(new SavingsAccount(new AccountNumber("2222222222"), "B", 2000, 500));

        assertTrue(report.noCreditAccounts());

        repository.save(new CreditAccount(new AccountNumber("3333333333"), "C", 0, 5000));
        assertFalse(report.noCreditAccounts());
    }

    @Test
    void anyMatchStopsAfterFirstMatch() {
        List<BankAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("1111111111"), "A", 1000),
                new DebitAccount(new AccountNumber("2222222222"), "B", 1000),
                new DebitAccount(new AccountNumber("3333333333"), "C", 1000)
        );
        int[] calls = {0};

        boolean hasRich = accounts.stream().anyMatch(account -> {
            calls[0]++;
            return account.getBalance() >= 1000;
        });

        assertTrue(hasRich);
        assertEquals(1, calls[0]);
    }

    @Test
    void findFirstRichAccountReturnsPresentOptional() {
        open("1111111111", "A", 50_000, false);
        BankAccount rich = open("2222222222", "B", 150_000, false);

        Optional<BankAccount> found = report.findFirstRichAccount(100_000);

        assertTrue(found.isPresent());
        assertSame(rich, found.get());
    }

    @Test
    void findFirstRichAccountReturnsEmptyOptional() {
        open("1111111111", "A", 50_000, false);

        assertTrue(report.findFirstRichAccount(100_000).isEmpty());
    }

    @Test
    void findFirstRichAccountSupportsOrElseThrowAndMap() {
        open("1111111111", "A", 150_000, false);

        BankAccount account = report.findFirstRichAccount(100_000)
                .orElseThrow(() -> new IllegalStateException("No rich account"));
        assertEquals(150_000.0, account.getBalance());

        String label = report.findFirstRichAccount(1_000_000)
                .map(a -> a.getId().value())
                .orElse("not found");
        assertEquals("not found", label);
    }

    @Test
    void totalBalanceIsZeroForEmptyRepository() {
        assertEquals(0.0, report.totalBalance());
    }

    @Test
    void totalBalanceSumsAllBalances() {
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 2000, false);
        repository.save(new SavingsAccount(new AccountNumber("3333333333"), "C", 3000, 500));

        assertEquals(6000.0, report.totalBalance());
    }

    @Test
    void averageBalanceIsEmptyForEmptyRepository() {
        assertTrue(report.averageBalance().isEmpty());
    }

    @Test
    void averageBalanceAveragesAllBalances() {
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 2000, false);

        assertEquals(1500.0, report.averageBalance().orElseThrow());
    }

    @Test
    void richestAccountFindsMaximum() {
        open("1111111111", "A", 1000, false);
        BankAccount rich = open("2222222222", "B", 5000, false);
        open("3333333333", "C", 3000, false);

        assertEquals(rich, report.richestAccount().orElseThrow());
    }

    @Test
    void richestAccountIsEmptyForEmptyRepository() {
        assertTrue(report.richestAccount().isEmpty());
    }
}
