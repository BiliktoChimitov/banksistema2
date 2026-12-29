package com.example.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private InMemoryRepository<AccountNumber, BankAccount> repository;
    private AccountService accounts;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository<>();
        accounts = new AccountService(repository);
    }

    @Test
    void openedAccountCanBeFound() {
        AccountNumber number = new AccountNumber("0000000001");
        BankAccount account = new DebitAccount(number, "Чимитов Биликто Гармаевич", 1000);

        accounts.open(account);

        assertSame(account, accounts.find(number).orElseThrow());
        assertEquals(1, repository.size());
    }

    @Test
    void reopeningSameIdFollowsRepositoryContract() {
        AccountNumber number = new AccountNumber("0000000001");
        BankAccount oldAccount = new DebitAccount(number, "Иван", 1000);
        BankAccount newAccount = new DebitAccount(number, "Петр", 5000);

        accounts.open(oldAccount);
        accounts.open(newAccount);

        assertEquals(1, repository.size());
        assertSame(newAccount, accounts.find(number).orElseThrow());
    }

    @Test
    void closedAccountIsNoLongerAvailable() {
        AccountNumber number = new AccountNumber("0000000001");
        accounts.open(new DebitAccount(number, "Иван", 1000));

        assertTrue(accounts.close(number));
        assertFalse(repository.existsById(number));
        assertTrue(accounts.find(number).isEmpty());
    }

    @Test
    void closingMissingAccountReturnsFalse() {
        assertFalse(accounts.close(new AccountNumber("0000000009")));
    }

    @Test
    void findMissingAccountReturnsEmptyOptional() {
        assertTrue(accounts.find(new AccountNumber("0000000009")).isEmpty());
    }

    @Test
    void nullAccountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> accounts.open(null));
    }
}
