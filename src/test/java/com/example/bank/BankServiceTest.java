package com.example.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BankServiceTest {

    private InMemoryRepository<AccountNumber, BankAccount> repository;
    private BlockedAccountRegistry blockedAccounts;
    private BankService bank;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository<>();
        blockedAccounts = new BlockedAccountRegistry();
        TransferService transferService = new TransferService(
                new NoCommission(),
                new FakeNotificationService(),
                blockedAccounts,
                new TransactionJournal()
        );
        bank = new BankService(repository, transferService, blockedAccounts);
    }

    @Test
    void openedAccountCanBeFound() {
        AccountNumber number = new AccountNumber("0000000001");
        BankAccount account = new DebitAccount(number, "Чимитов Биликто Гармаевич", 1000);

        bank.openAccount(account);

        assertSame(account, bank.findAccount(number));
        assertEquals(1, repository.size());
    }

    @Test
    void reopeningSameIdFollowsRepositoryContract() {
        AccountNumber number = new AccountNumber("0000000001");
        BankAccount oldAccount = new DebitAccount(number, "Иван", 1000);
        BankAccount newAccount = new DebitAccount(number, "Петр", 5000);

        bank.openAccount(oldAccount);
        bank.openAccount(newAccount);

        assertEquals(1, repository.size());
        assertSame(newAccount, bank.findAccount(number));
    }

    @Test
    void closedAccountIsNoLongerAvailable() {
        AccountNumber number = new AccountNumber("0000000001");
        bank.openAccount(new DebitAccount(number, "Иван", 1000));

        assertTrue(bank.closeAccount(number));
        assertFalse(repository.existsById(number));
        assertNull(bank.findAccount(number));
    }

    @Test
    void closingMissingAccountReturnsFalse() {
        assertFalse(bank.closeAccount(new AccountNumber("0000000009")));
    }

    @Test
    void nullAccountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> bank.openAccount(null));
    }

    @Test
    void transferByNumbersChangesBothBalances() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        bank.openAccount(from);
        bank.openAccount(to);

        bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 300);

        assertEquals(700.0, from.getBalance());
        assertEquals(800.0, to.getBalance());
    }

    @Test
    void transferFromMissingAccountThrowsException() {
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        bank.openAccount(to);

        assertThrows(IllegalArgumentException.class, () ->
                bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 100));
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void transferToMissingAccountThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        bank.openAccount(from);

        assertThrows(IllegalArgumentException.class, () ->
                bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 100));
        assertEquals(1000.0, from.getBalance());
    }

    @Test
    void transferFromBlockedAccountThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        bank.openAccount(from);
        bank.openAccount(to);
        blockedAccounts.block(from.getNumber());

        assertThrows(IllegalStateException.class, () ->
                bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 100));
        assertEquals(1000.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void transferWithoutEnoughMoneyThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 100);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        bank.openAccount(from);
        bank.openAccount(to);

        assertThrows(InsufficientFundsException.class, () ->
                bank.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 500));
        assertEquals(100.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    private BankAccount open(String number, String owner, double balance, boolean credit) {
        BankAccount account = credit
                ? new CreditAccount(new AccountNumber(number), owner, 0, balance)
                : new DebitAccount(new AccountNumber(number), owner, balance);
        bank.openAccount(account);
        return account;
    }

    @Test
    void sortsByBalanceAscending() {
        BankAccount rich = open("1111111111", "A", 5000, false);
        BankAccount poor = open("2222222222", "B", 1000, false);

        List<BankAccount> sorted = bank.sortedAccounts(
                Comparator.comparingDouble(BankAccount::getBalance));

        assertEquals(List.of(poor, rich), sorted);
    }

    @Test
    void sortsByBalanceDescending() {
        BankAccount rich = open("1111111111", "A", 5000, false);
        BankAccount poor = open("2222222222", "B", 1000, false);

        List<BankAccount> sorted = bank.sortedAccounts(
                Comparator.comparingDouble(BankAccount::getBalance).reversed());

        assertEquals(List.of(rich, poor), sorted);
    }

    @Test
    void sortsByAccountNumber() {
        BankAccount second = open("2222222222", "B", 1000, false);
        BankAccount first = open("1111111111", "A", 5000, false);

        List<BankAccount> sorted = bank.sortedAccounts(
                Comparator.comparing((BankAccount a) -> a.getId().value()));

        assertEquals(List.of(first, second), sorted);
    }

    @Test
    void sortsByTypeThenBalance() {
        BankAccount savings = open("4444444444", "D", 2000, false);
        BankAccount debitHigh = open("2222222222", "B", 1000, false);
        BankAccount debitLow = open("3333333333", "C", 500, false);
        BankAccount credit = open("1111111111", "A", 1000, true);

        List<BankAccount> sorted = bank.sortedAccounts(
                Comparator.comparing((BankAccount a) -> a.getClass().getSimpleName())
                        .thenComparingDouble(BankAccount::getBalance));

        assertEquals(List.of(credit, debitLow, debitHigh, savings), sorted);
    }

    @Test
    void sortingDoesNotChangeRepositoryOrder() {
        BankAccount first = open("3333333333", "C", 3000, false);
        BankAccount second = open("1111111111", "A", 1000, false);
        BankAccount third = open("2222222222", "B", 2000, false);
        List<BankAccount> before = repository.findAll();

        bank.sortedAccounts(Comparator.comparingDouble(BankAccount::getBalance));

        assertEquals(before, repository.findAll());
        assertEquals(3, repository.size());
    }

    @Test
    void findRichAccountsReturnsNoMatches() {
        open("1111111111", "A", 500, false);

        assertTrue(bank.findRichAccounts(1000).isEmpty());
    }

    @Test
    void findRichAccountsReturnsOneMatch() {
        open("1111111111", "A", 500, false);
        BankAccount rich = open("2222222222", "B", 1500, false);

        assertEquals(List.of(rich), bank.findRichAccounts(1000));
    }

    @Test
    void findRichAccountsReturnsSeveralMatches() {
        BankAccount first = open("1111111111", "A", 3000, false);
        BankAccount second = open("2222222222", "B", 2000, false);
        open("3333333333", "C", 500, false);

        List<BankAccount> found = bank.findRichAccounts(1000);

        assertEquals(2, found.size());
        assertTrue(found.containsAll(List.of(first, second)));
    }

    @Test
    void findRichAccountsDoesNotChangeRepository() {
        open("1111111111", "A", 3000, false);
        List<BankAccount> before = repository.findAll();

        bank.findRichAccounts(0);

        assertEquals(before, repository.findAll());
        assertEquals(1, repository.size());
    }

    @Test
    void findDebitAccountsReturnsOnlyDebitAccounts() {
        BankAccount debit = open("1111111111", "A", 1000, false);
        bank.openAccount(new SavingsAccount(new AccountNumber("2222222222"), "B", 2000, 500));
        bank.openAccount(new CreditAccount(new AccountNumber("3333333333"), "C", 0, 5000));

        assertEquals(List.of(debit), bank.findDebitAccounts());
    }

    @Test
    void findAccountsByOwnerFiltersByOwner() {
        BankAccount first = open("1111111111", "Иван", 1000, false);
        open("2222222222", "Петр", 1000, false);

        assertEquals(List.of(first), bank.findAccountsByOwner("Иван"));
        assertTrue(bank.findAccountsByOwner("Нет такого").isEmpty());
    }

    @Test
    void streamFiltersWorkOnEmptyRepository() {
        assertTrue(bank.findRichAccounts(0).isEmpty());
        assertTrue(bank.findDebitAccounts().isEmpty());
        assertTrue(bank.findAccountsByOwner("Иван").isEmpty());
    }

    @Test
    void getAccountSummariesConvertsTypeAndBalance() {
        BankAccount debit = open("1111111111", "Иван", 1000, false);
        BankAccount savings = new SavingsAccount(new AccountNumber("2222222222"), "Петр", 2000, 500);
        bank.openAccount(savings);
        List<BankAccount> before = repository.findAll();

        List<AccountSummary> summaries = bank.getAccountSummaries();

        assertEquals(2, summaries.size());
        assertTrue(summaries.contains(new AccountSummary(debit.getId(), "DebitAccount", 1000)));
        assertTrue(summaries.contains(new AccountSummary(savings.getId(), "SavingsAccount", 2000)));
        assertEquals(before, repository.findAll());
    }

    @Test
    void getAccountSummariesIsEmptyForEmptyRepository() {
        assertTrue(bank.getAccountSummaries().isEmpty());
    }

    @Test
    void richestFirstSortsByBalanceDescending() {
        BankAccount rich = open("1111111111", "A", 5000, false);
        BankAccount middle = open("2222222222", "B", 3000, false);
        BankAccount poor = open("3333333333", "C", 1000, false);

        assertEquals(List.of(rich, middle, poor), bank.richestFirst());
    }

    @Test
    void sortedByNumberUsesAccountNumber() {
        open("3333333333", "C", 1000, false);
        open("1111111111", "A", 5000, false);
        open("2222222222", "B", 3000, false);

        List<String> numbers = bank.sortedByNumber().stream()
                .map(a -> a.getId().value())
                .toList();

        assertEquals(List.of("1111111111", "2222222222", "3333333333"), numbers);
    }

    @Test
    void sortedByTypeThenBalanceKeepsTypeGroups() {
        BankAccount credit = open("1111111111", "A", 1000, true);
        BankAccount debitHigh = open("2222222222", "B", 2000, false);
        BankAccount debitLow = open("3333333333", "C", 1000, false);

        List<BankAccount> sorted = bank.sortedByTypeThenBalance();

        assertEquals(List.of(credit, debitLow, debitHigh), sorted);
    }

    @Test
    void sortedByOwnerThenNumberUsesBothKeys() {
        BankAccount ivanSecond = open("2222222222", "Иван", 1000, false);
        BankAccount ivanFirst = open("1111111111", "Иван", 1000, false);
        BankAccount petr = open("0000000001", "Петр", 1000, false);

        List<BankAccount> sorted = bank.sortedByOwnerThenNumber();

        assertEquals(List.of(ivanFirst, ivanSecond, petr), sorted);
    }

    @Test
    void streamSortingDoesNotChangeRepository() {
        open("1111111111", "A", 5000, false);
        open("2222222222", "B", 1000, false);
        List<BankAccount> before = repository.findAll();

        bank.richestFirst();
        bank.sortedByNumber();
        bank.sortedByTypeThenBalance();
        bank.sortedByOwnerThenNumber();

        assertEquals(before, repository.findAll());
    }

    @Test
    void hasBlockedAccountsIsFalseWhenNobodyIsBlocked() {
        open("1111111111", "A", 1000, false);

        assertFalse(bank.hasBlockedAccounts());
    }

    @Test
    void hasBlockedAccountsIsTrueWhenAccountIsBlocked() {
        BankAccount account = open("1111111111", "A", 1000, false);
        blockedAccounts.block(account.getNumber());

        assertTrue(bank.hasBlockedAccounts());
    }

    @Test
    void allAccountsPositiveChecksEveryBalance() {
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 1, false);

        assertTrue(bank.allAccountsPositive());

        open("3333333333", "C", 0, true);
        assertFalse(bank.allAccountsPositive());
    }

    @Test
    void noCreditAccountsUsesNoneMatch() {
        open("1111111111", "A", 1000, false);
        bank.openAccount(new SavingsAccount(new AccountNumber("2222222222"), "B", 2000, 500));

        assertTrue(bank.noCreditAccounts());

        bank.openAccount(new CreditAccount(new AccountNumber("3333333333"), "C", 0, 5000));
        assertFalse(bank.noCreditAccounts());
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

        Optional<BankAccount> found = bank.findFirstRichAccount(100_000);

        assertTrue(found.isPresent());
        assertSame(rich, found.get());
    }

    @Test
    void findFirstRichAccountReturnsEmptyOptional() {
        open("1111111111", "A", 50_000, false);

        assertTrue(bank.findFirstRichAccount(100_000).isEmpty());
    }

    @Test
    void findFirstRichAccountSupportsOrElseThrowAndMap() {
        open("1111111111", "A", 150_000, false);

        BankAccount account = bank.findFirstRichAccount(100_000)
                .orElseThrow(() -> new IllegalStateException("No rich account"));
        assertEquals(150_000.0, account.getBalance());

        String label = bank.findFirstRichAccount(1_000_000)
                .map(a -> a.getId().value())
                .orElse("not found");
        assertEquals("not found", label);
    }

    @Test
    void totalBalanceIsZeroForEmptyRepository() {
        assertEquals(0.0, bank.totalBalance());
    }

    @Test
    void totalBalanceSumsAllBalances() {
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 2000, false);
        bank.openAccount(new SavingsAccount(new AccountNumber("3333333333"), "C", 3000, 500));

        assertEquals(6000.0, bank.totalBalance());
    }

    @Test
    void averageBalanceIsEmptyForEmptyRepository() {
        assertTrue(bank.averageBalance().isEmpty());
    }

    @Test
    void averageBalanceAveragesAllBalances() {
        open("1111111111", "A", 1000, false);
        open("2222222222", "B", 2000, false);

        assertEquals(1500.0, bank.averageBalance().orElseThrow());
    }

    @Test
    void richestAccountFindsMaximum() {
        open("1111111111", "A", 1000, false);
        BankAccount rich = open("2222222222", "B", 5000, false);
        open("3333333333", "C", 3000, false);

        assertEquals(rich, bank.richestAccount().orElseThrow());
    }

    @Test
    void richestAccountIsEmptyForEmptyRepository() {
        assertTrue(bank.richestAccount().isEmpty());
    }
}
