package com.example.bank;

import com.example.bank.application.AccountService;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import com.example.bank.adapters.InMemoryAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private InMemoryAccountRepository repository;
    private AccountService accounts;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAccountRepository();
        accounts = new AccountService(repository);
    }

    @Test
    void openedAccountCanBeFound() {
        AccountNumber number = new AccountNumber("0000000001");
        BankAccount account = new DebitAccount(number, "Чимитов Биликто Гармаевич", 1000);

        accounts.open(account);

        assertSame(account, accounts.find(number).orElseThrow());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void reopeningSameIdFollowsRepositoryContract() {
        AccountNumber number = new AccountNumber("0000000001");
        BankAccount oldAccount = new DebitAccount(number, "Иван", 1000);
        BankAccount newAccount = new DebitAccount(number, "Петр", 5000);

        accounts.open(oldAccount);
        accounts.open(newAccount);

        assertEquals(1, repository.findAll().size());
        assertSame(newAccount, accounts.find(number).orElseThrow());
    }

    @Test
    void closedAccountIsNoLongerAvailable() {
        AccountNumber number = new AccountNumber("0000000001");
        accounts.open(new DebitAccount(number, "Иван", 1000));

        assertTrue(accounts.close(number));
        assertTrue(repository.findById(number).isEmpty());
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
