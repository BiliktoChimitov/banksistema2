package com.example.bank;

import com.example.bank.domain.CommissionPolicy;

public class NoCommission implements CommissionPolicy {
    @Override
    public double calculate(double amount) {
        return 0; // Комиссия всегда 0
    }
}