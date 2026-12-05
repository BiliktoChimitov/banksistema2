package com.example.bank;

public class CreditAccount extends BankAccount {

    private final double creditLimit;

    public CreditAccount(AccountNumber number, String owner, double initialBalance, double creditLimit) {
        super(number, owner, initialBalance);
        if (creditLimit < 0) {
            throw new IllegalArgumentException("Кредитный лимит не может быть отрицательным");
        }
        if (initialBalance < -creditLimit) {
            throw new IllegalArgumentException("Начальный баланс не может быть меньше кредитного лимита");
        }
        this.creditLimit = creditLimit;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            return false;
        }
        // Проверяем, что после снятия баланс не упадет ниже -creditLimit
        if (getBalance() - amount < -creditLimit) {
            return false;
        }
        setBalance(getBalance() - amount);
        return true;
    }
}
