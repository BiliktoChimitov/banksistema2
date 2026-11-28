package com.example.bank;

public class TransferService {

    public boolean transfer(BankAccount from, BankAccount to, double amount) {
        // 1. Сумма перевода должна быть больше нуля
        if (amount <= 0) {
            return false;
        }

        // 2. Нельзя переводить на тот же самый счёт
        if (from == to) {
            return false;
        }

        // 3-4. Списание по правилам конкретного типа счёта.
        // Если списание невозможно — перевод неуспешен, баланс получателя не меняется.
        if (!from.withdraw(amount)) {
            return false;
        }

        // 6. При успешном переводе — зачисляем получателю
        to.deposit(amount);
        return true;
    }
}