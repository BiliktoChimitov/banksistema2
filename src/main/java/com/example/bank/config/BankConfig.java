package com.example.bank.config;

import com.example.bank.AccountNumber;
import com.example.bank.BankAccount;
import com.example.bank.AccountService;
import com.example.bank.BankReportService;
import com.example.bank.TransferApplicationService;
import com.example.bank.BlockedAccountRegistry;
import com.example.bank.CommissionPolicy;
import com.example.bank.ConsoleNotificationAdapter;
import com.example.bank.LoggingNotificationDecorator;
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
    public CommissionPolicy commissionPolicy() {
        return new NoCommission();
    }

    @Bean
    public NotificationService notificationService() {
        return new LoggingNotificationDecorator(new ConsoleNotificationAdapter());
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
    public AccountService accountService(Repository<AccountNumber, BankAccount> accountRepository) {
        return new AccountService(accountRepository);
    }

    @Bean
    public TransferApplicationService transferApplicationService(
            Repository<AccountNumber, BankAccount> accountRepository,
            TransferService transferService) {
        return new TransferApplicationService(accountRepository, transferService);
    }

    @Bean
    public BankReportService bankReportService(Repository<AccountNumber, BankAccount> accountRepository,
                                               BlockedAccountRegistry blockedAccountRegistry) {
        return new BankReportService(accountRepository, blockedAccountRegistry);
    }
}
