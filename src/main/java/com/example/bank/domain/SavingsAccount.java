package com.example.bank.domain;

public class SavingsAccount extends BankAccount {

    private final double minimumBalance;

    public SavingsAccount(AccountNumber number, String owner, double initialBalance, double minimumBalance) {
        super(number, owner, initialBalance);
        if (minimumBalance < 0) {
            throw new IllegalArgumentException("Минимальный остаток не может быть отрицательным");
        }
        if (initialBalance < minimumBalance) {
            throw new IllegalArgumentException("Начальный баланс меньше минимального");
        }
        this.minimumBalance = minimumBalance;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    @Override
    protected double getAvailableAmount() {
        return getBalance() - minimumBalance;
    }
}