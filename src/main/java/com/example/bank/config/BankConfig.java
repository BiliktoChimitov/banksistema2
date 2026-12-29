package com.example.bank.config;

import com.example.bank.AccountNumber;
import com.example.bank.BankAccount;
import com.example.bank.BankService;
import com.example.bank.BlockedAccountRegistry;
import com.example.bank.CommissionPolicy;
import com.example.bank.ConsoleNotificationService;
import com.example.bank.InMemoryRepository;
import com.example.bank.NoCommission;
import com.example.bank.NotificationService;
import com.example.bank.Repository;
import com.example.bank.TransactionJournal;
import com.example.bank.TransferService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BankConfig {

    @Bean
    public Repository<AccountNumber, BankAccount> accountRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public CommissionPolicy commissionPolicy() {
        return new NoCommission();
    }

    @Bean
    public NotificationService notificationService() {
        return new ConsoleNotificationService();
    }

    @Bean
    public BlockedAccountRegistry blockedAccountRegistry() {
        return new BlockedAccountRegistry();
    }

    @Bean
    public TransactionJournal transactionJournal() {
        return new TransactionJournal();
    }

    @Bean
    public TransferService transferService(CommissionPolicy commissionPolicy,
                                           NotificationService notificationService,
                                           BlockedAccountRegistry blockedAccountRegistry,
                                           TransactionJournal transactionJournal) {
        return new TransferService(commissionPolicy, notificationService,
                blockedAccountRegistry, transactionJournal);
    }

    @Bean
    public BankService bankService(Repository<AccountNumber, BankAccount> accountRepository,
                                   TransferService transferService,
                                   BlockedAccountRegistry blockedAccountRegistry) {
        return new BankService(accountRepository, transferService, blockedAccountRegistry);
    }
}
