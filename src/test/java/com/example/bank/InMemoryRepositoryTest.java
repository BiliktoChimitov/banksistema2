package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {

    private Repository<AccountNumber, BankAccount> repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository<>();
    }

    @Test
    void savedAccountCanBeFoundById() {
        AccountNumber id = new AccountNumber("0000000001");
        BankAccount account = new DebitAccount(id, "Чимитов Биликто Гармаевич", 1000);

        repository.save(account);

        assertSame(account, repository.findById(id));
    }

    @Test
    void existsByIdIsTrueOnlyForExistingId() {
        AccountNumber id = new AccountNumber("0000000001");
        repository.save(new DebitAccount(id, "Иван", 1000));

        assertTrue(repository.existsById(id));
        assertFalse(repository.existsById(new AccountNumber("0000000002")));
    }

    @Test
    void sizeIncreasesAfterSavingNewId() {
        repository.save(new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000));
        repository.save(new DebitAccount(new AccountNumber("0000000002"), "Петр", 2000));

        assertEquals(2, repository.size());
    }

    @Test
    void savingSameIdReplacesOldValue() {
        AccountNumber id = new AccountNumber("0000000001");
        BankAccount oldAccount = new DebitAccount(id, "Иван", 1000);
        BankAccount newAccount = new DebitAccount(id, "Петр", 5000);

        repository.save(oldAccount);
        repository.save(newAccount);

        assertEquals(1, repository.size());
        assertSame(newAccount, repository.findById(id));
    }

    @Test
    void findByIdReturnsNullForMissingId() {
        assertNull(repository.findById(new AccountNumber("0000000009")));
    }

    @Test
    void saveNullIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    }

    @Test
    void deleteByIdRemovesExistingObject() {
        AccountNumber id = new AccountNumber("0000000001");
        repository.save(new DebitAccount(id, "Иван", 1000));

        assertTrue(repository.deleteById(id));
        assertFalse(repository.existsById(id));
        assertEquals(0, repository.size());
    }

    @Test
    void deleteByIdReturnsFalseForMissingId() {
        assertFalse(repository.deleteById(new AccountNumber("0000000009")));
    }

    @Test
    void findAllReturnsAllSavedValues() {
        BankAccount first = new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000);
        BankAccount second = new DebitAccount(new AccountNumber("0000000002"), "Петр", 2000);
        repository.save(first);
        repository.save(second);

        List<BankAccount> all = repository.findAll();

        assertEquals(2, all.size());
        assertTrue(all.contains(first));
        assertTrue(all.contains(second));
    }

    @Test
    void findAllReturnsCopyOfInternalCollection() {
        BankAccount account = new DebitAccount(new AccountNumber("0000000001"), "Иван", 1000);
        repository.save(account);

        repository.findAll().clear();

        assertEquals(1, repository.size());
        assertTrue(repository.existsById(new AccountNumber("0000000001")));
    }
}
