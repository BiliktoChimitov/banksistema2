package com.example.bank;

import com.example.bank.adapters.InMemoryAccountRepository;
import com.example.bank.ports.AccountRepository;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryAccountRepositoryTest {

    @Test
    void savedAccountCanBeFoundById() {
        AccountRepository repository = new InMemoryAccountRepository();
        BankAccount account = new DebitAccount(new AccountNumber("1111111111"), "Иван", 1000);

        repository.save(account);

        assertSame(account, repository.findById(new AccountNumber("1111111111")).orElseThrow());
    }

    @Test
    void missingAccountReturnsEmptyOptional() {
        AccountRepository repository = new InMemoryAccountRepository();

        assertTrue(repository.findById(new AccountNumber("9999999999")).isEmpty());
    }
}
