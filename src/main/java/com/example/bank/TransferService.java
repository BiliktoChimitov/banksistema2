package com.example.bank;

public class TransferService {

    // 1. Зависимость для расчета комиссии (Этап 4)
    private final CommissionPolicy commissionPolicy;

    // 2. Зависимость для отправки уведомлений (Этап 5)
    private final NotificationService notificationService;

    // Конструктор, принимающий обе зависимости
    public TransferService(CommissionPolicy commissionPolicy, NotificationService notificationService) {
        this.commissionPolicy = commissionPolicy;
        this.notificationService = notificationService;
    }

    public boolean transfer(BankAccount from, BankAccount to, double amount) {
        // Проверка на положительную сумму
        if (amount <= 0) {
            return false;
        }

        // Проверка, что счета разные
        if (from == to) {
            return false;
        }

        // Вычисляем комиссию и общую сумму к списанию
        double commission = commissionPolicy.calculate(amount);
        double totalToWithdraw = amount + commission;

        // Пытаемся списать деньги. Если не хватает (с учетом комиссии) — выходим.
        if (!from.withdraw(totalToWithdraw)) {
            return false;
        }

        // Зачисляем ровно сумму перевода (без комиссии) получателю
        to.deposit(amount);

        // Отправляем уведомление только при УСПЕШНОМ переводе (Этап 5)
        notificationService.notify("Transfer " + amount + " completed");

        return true;
    }
}