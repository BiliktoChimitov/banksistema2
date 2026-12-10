package com.example.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        bank = new BankService(repository, transferService);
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
}
