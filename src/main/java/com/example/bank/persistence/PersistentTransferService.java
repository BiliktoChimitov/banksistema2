package com.example.bank.persistence;

import com.example.bank.AccountNotFoundException;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.TransferService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersistentTransferService {

    private final TransferService transferService;
    private final JpaAccountRepository accounts;
    private final TransferJpaRepository transfers;

    public PersistentTransferService(TransferService transferService,
                                     JpaAccountRepository accounts,
                                     TransferJpaRepository transfers) {
        this.transferService = transferService;
        this.accounts = accounts;
        this.transfers = transfers;
    }

    @Transactional
    public void transfer(AccountNumber from, AccountNumber to, double amount) {
        AccountNumber first = from.value().compareTo(to.value()) <= 0 ? from : to;
        AccountNumber second = first == from ? to : from;

        BankAccount firstAccount = lock(first);
        BankAccount secondAccount = lock(second);
        BankAccount source = first == from ? firstAccount : secondAccount;
        BankAccount target = first == from ? secondAccount : firstAccount;

        transferService.transfer(source, target, amount);

        accounts.save(source);
        accounts.save(target);
        transfers.save(new TransferEntity(from.value(), to.value(), amount, "SUCCESS", LocalDateTime.now()));
    }

    private BankAccount lock(AccountNumber number) {
        BankAccount account = accounts.findForUpdate(number);
        if (account == null) {
            throw new AccountNotFoundException(number.value());
        }
        return account;
    }
}
