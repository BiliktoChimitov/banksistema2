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
}
