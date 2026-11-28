package com.example.bank;

public class TransferService {

    // Добавили поле для хранения политики комиссии
    private final CommissionPolicy commissionPolicy;

    // Конструктор, через который передается политика
    public TransferService(CommissionPolicy commissionPolicy) {
        this.commissionPolicy = commissionPolicy;
    }

    public boolean transfer(BankAccount from, BankAccount to, double amount) {
        // 1. Сумма перевода должна быть больше нуля
        if (amount <= 0) {
            return false;
        }

        // 2. Нельзя переводить на тот же самый счёт
        if (from == to) {
            return false;
        }

        // Вычисляем комиссию
        double commission = commissionPolicy.calculate(amount);
        // Общая сумма к списанию (сумма перевода + комиссия)
        double totalToWithdraw = amount + commission;

        // 3-4. Пытаемся списать общую сумму.
        // Если на счету не хватает денег даже с учетом комиссии, withdraw вернет false,
        // и мы выйдем из метода, ничего не изменив.
        if (!from.withdraw(totalToWithdraw)) {
            return false;
        }

        // 6. Если списание прошло успешно, зачисляем получателю РОВНО amount (без комиссии)
        to.deposit(amount);
        return true;
    }
}