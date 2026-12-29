package com.example.bank.persistence;

import com.example.bank.AccountNumber;
import com.example.bank.BankAccount;
import com.example.bank.CreditAccount;
import com.example.bank.DebitAccount;
import com.example.bank.Repository;
import com.example.bank.SavingsAccount;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JpaAccountRepository implements Repository<AccountNumber, BankAccount> {

    private final AccountJpaRepository jpa;

    public JpaAccountRepository(AccountJpaRepository jpa) {
        this.jpa = jpa;
    }

    public BankAccount findForUpdate(AccountNumber id) {
        return jpa.findForUpdate(id.value()).map(this::toDomain).orElse(null);
    }

    @Override
    public void save(BankAccount value) {
        if (value == null) {
            throw new IllegalArgumentException("Value must not be null");
        }
        jpa.save(toEntity(value));
    }

    @Override
    public BankAccount findById(AccountNumber id) {
        return jpa.findById(id.value()).map(this::toDomain).orElse(null);
    }

    @Override
    public boolean existsById(AccountNumber id) {
        return jpa.existsById(id.value());
    }

    @Override
    public boolean deleteById(AccountNumber id) {
        if (!jpa.existsById(id.value())) {
            return false;
        }
        jpa.deleteById(id.value());
        return true;
    }

    @Override
    public List<BankAccount> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public int size() {
        return (int) jpa.count();
    }

    private AccountEntity toEntity(BankAccount account) {
        String number = account.getNumber().value();
        String owner = account.getOwner();
        double balance = account.getBalance();
        if (account instanceof DebitAccount) {
            return new AccountEntity(number, "DEBIT", owner, balance, 0);
        }
        if (account instanceof SavingsAccount savings) {
            return new AccountEntity(number, "SAVINGS", owner, balance, savings.getMinimumBalance());
        }
        if (account instanceof CreditAccount credit) {
            return new AccountEntity(number, "CREDIT", owner, balance, credit.getCreditLimit());
        }
        throw new IllegalArgumentException("Unsupported account: " + account.getClass().getSimpleName());
    }

    private BankAccount toDomain(AccountEntity entity) {
        AccountNumber number = new AccountNumber(entity.getNumber());
        return switch (entity.getType()) {
            case "DEBIT" -> new DebitAccount(number, entity.getOwner(), entity.getBalance());
            case "SAVINGS" -> new SavingsAccount(number, entity.getOwner(), entity.getBalance(), entity.getLimit());
            case "CREDIT" -> new CreditAccount(number, entity.getOwner(), entity.getBalance(), entity.getLimit());
            default -> throw new IllegalStateException("Unknown account type: " + entity.getType());
        };
    }
}
