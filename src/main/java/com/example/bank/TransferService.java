package com.example.bank;

import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CommissionPolicy;
import com.example.bank.domain.InsufficientFundsException;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;
import com.example.bank.ports.NotificationService;

public class TransferService {

    private static final double TRANSFER_LIMIT = 50_000;

    // 1. Зависимость для расчета комиссии (этап 4)
    private final CommissionPolicy commissionPolicy;

    // 2. Зависимость для отправки уведомлений (этап 5)
    private final NotificationService notificationService;

    // 3. Реестр заблокированных счетов (этап 2, 10 октября)
    private final BlockedAccountRegistry blockedAccounts;

    // 4. Журнал транзакций (этап 3, 10 октября)
    private final TransactionJournal journal;

    private long nextTransactionId = 1;

    // Конструктор, принимающий все зависимости
    public TransferService(CommissionPolicy commissionPolicy,
                           NotificationService notificationService,
                           BlockedAccountRegistry blockedAccounts,
                           TransactionJournal journal) {
        this.commissionPolicy = commissionPolicy;
        this.notificationService = notificationService;
        this.blockedAccounts = blockedAccounts;
        this.journal = journal;
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        // Проверка на положительную сумму
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        // Проверка, что счета разные
        if (from.equals(to)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // Проверка лимита перевода
        if (amount > TRANSFER_LIMIT) {
            throw new TransferLimitExceededException("Transfer limit exceeded");
        }

        // Проверка, что счет отправителя не заблокирован (этап 2, 10 октября)
        if (blockedAccounts.isBlocked(from.getNumber())) {
            throw new IllegalStateException("Source account is blocked");
        }

        // Вычисляем комиссию и общую сумму к списанию
        double commission = commissionPolicy.calculate(amount);
        double totalToWithdraw = amount + commission;

        // Списываем деньги. При нехватке средств withdraw() выбросит
        // InsufficientFundsException до изменения баланса.
        from.withdraw(totalToWithdraw);

        // Зачисляем ровно сумму перевода (без комиссии) получателю
        to.deposit(amount);

        // После успешного перевода фиксируем его в журнале (этап 3, 10 октября)
        journal.add(new Transaction(
                nextTransactionId++,
                TransactionType.TRANSFER,
                from.getNumber(),
                amount,
                TransactionStatus.SUCCESS
        ));

        // Отправляем уведомление только при УСПЕШНОМ переводе (этап 5)
        notificationService.notify("Transfer " + amount + " completed");
    }
}
