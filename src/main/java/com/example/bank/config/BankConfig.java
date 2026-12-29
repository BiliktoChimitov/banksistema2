package com.example.bank.config;

import com.example.bank.BlockedAccountRegistry;
import com.example.bank.LoggingNotificationDecorator;
import com.example.bank.NoCommission;
import com.example.bank.TransactionJournal;
import com.example.bank.TransferService;
import com.example.bank.adapters.ConsoleNotificationAdapter;
import com.example.bank.application.AccountService;
import com.example.bank.application.BankReportService;
import com.example.bank.application.TransferApplicationService;
import com.example.bank.domain.CommissionPolicy;
import com.example.bank.ports.AccountRepository;
import com.example.bank.ports.NotificationService;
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
    public AccountService accountService(AccountRepository accountRepository) {
        return new AccountService(accountRepository);
    }

    @Bean
    public TransferApplicationService transferApplicationService(AccountRepository accountRepository,
                                                                 TransferService transferService) {
        return new TransferApplicationService(accountRepository, transferService);
    }

    @Bean
    public BankReportService bankReportService(AccountRepository accountRepository,
                                               BlockedAccountRegistry blockedAccountRegistry) {
        return new BankReportService(accountRepository, blockedAccountRegistry);
    }
}
