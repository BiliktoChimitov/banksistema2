package com.example.bank;

import com.example.bank.adapters.InMemoryAccountRepository;
import com.example.bank.application.TransferApplicationService;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.InsufficientFundsException;
import com.example.bank.ports.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TransferApplicationServiceTest {

    private InMemoryAccountRepository repository;
    private BlockedAccountRegistry blockedAccounts;
    private TransferApplicationService transfers;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAccountRepository();
        blockedAccounts = new BlockedAccountRegistry();
        TransferService transferService = new TransferService(
                new NoCommission(),
                new FakeNotificationService(),
                blockedAccounts,
                new TransactionJournal()
        );
        transfers = new TransferApplicationService(repository, transferService);
    }

    @Test
    void transferByNumbersChangesBothBalances() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        repository.save(from);
        repository.save(to);

        transfers.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 300);

        assertEquals(700.0, from.getBalance());
        assertEquals(800.0, to.getBalance());
    }

    @Test
    void transferFromMissingAccountThrowsException() {
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        repository.save(to);

        assertThrows(IllegalArgumentException.class, () ->
                transfers.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 100));
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void transferToMissingAccountThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        repository.save(from);

        assertThrows(IllegalArgumentException.class, () ->
                transfers.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 100));
        assertEquals(1000.0, from.getBalance());
    }

    @Test
    void transferFromBlockedAccountThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        repository.save(from);
        repository.save(to);
        blockedAccounts.block(from.getNumber());

        assertThrows(IllegalStateException.class, () ->
                transfers.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 100));
        assertEquals(1000.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void transferWithoutEnoughMoneyThrowsException() {
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 100);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        repository.save(from);
        repository.save(to);

        assertThrows(InsufficientFundsException.class, () ->
                transfers.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 500));
        assertEquals(100.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void transferWorksWithAnyRepositoryImplementation() {
        Map<AccountNumber, BankAccount> storage = new HashMap<>();
        AccountRepository customRepository = new AccountRepository() {
            @Override
            public Optional<BankAccount> findById(AccountNumber id) {
                return Optional.ofNullable(storage.get(id));
            }

            @Override
            public void save(BankAccount value) {
                storage.put(value.getId(), value);
            }

            @Override
            public boolean deleteById(AccountNumber id) {
                return storage.remove(id) != null;
            }

            @Override
            public List<BankAccount> findAll() {
                return List.copyOf(storage.values());
            }
        };
        TransferService transferService = new TransferService(
                new NoCommission(),
                new FakeNotificationService(),
                blockedAccounts,
                new TransactionJournal()
        );
        TransferApplicationService service = new TransferApplicationService(customRepository, transferService);
        BankAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        BankAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);
        customRepository.save(from);
        customRepository.save(to);

        service.transfer(new AccountNumber("1111111111"), new AccountNumber("2222222222"), 300);

        assertEquals(700.0, from.getBalance());
        assertEquals(800.0, to.getBalance());
    }

    @Test
    void transferApplicationServiceHasOnlyTransferMethod() {
        List<String> publicMethods = Arrays.stream(TransferApplicationService.class.getDeclaredMethods())
                .filter(m -> java.lang.reflect.Modifier.isPublic(m.getModifiers()))
                .map(Method::getName)
                .distinct()
                .sorted()
                .toList();

        assertEquals(List.of("transfer"), publicMethods);
    }
}
