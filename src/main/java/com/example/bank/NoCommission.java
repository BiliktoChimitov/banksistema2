package com.example.bank;

public class NoCommission implements CommissionPolicy {
    @Override
    public double calculate(double amount) {
        return 0; // Комиссия всегда 0
    }
}