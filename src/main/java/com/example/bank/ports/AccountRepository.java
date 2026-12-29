package com.example.bank.ports;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    Optional<BankAccount> findById(AccountNumber number);

    void save(BankAccount account);

    boolean deleteById(AccountNumber number);

    List<BankAccount> findAll();
}
