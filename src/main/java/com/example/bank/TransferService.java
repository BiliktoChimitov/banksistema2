package com.example.bank;

public class TransferService {

    private static final double TRANSFER_LIMIT = 50_000;

    // 1. Зависимость для расчета комиссии (этап 4)
    private final CommissionPolicy commissionPolicy;

    // 2. Зависимость для отправки уведомлений (этап 5)
    private final NotificationService notificationService;

    // Конструктор, принимающий обе зависимости
    public TransferService(CommissionPolicy commissionPolicy, NotificationService notificationService) {
        this.commissionPolicy = commissionPolicy;
        this.notificationService = notificationService;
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

        // Вычисляем комиссию и общую сумму к списанию
        double commission = commissionPolicy.calculate(amount);
        double totalToWithdraw = amount + commission;

        // Списываем деньги. При нехватке средств withdraw() выбросит
        // InsufficientFundsException до изменения баланса.
        from.withdraw(totalToWithdraw);

        // Зачисляем ровно сумму перевода (без комиссии) получателю
        to.deposit(amount);

        // Отправляем уведомление только при УСПЕШНОМ переводе (этап 5)
        notificationService.notify("Transfer " + amount + " completed");
    }
}
