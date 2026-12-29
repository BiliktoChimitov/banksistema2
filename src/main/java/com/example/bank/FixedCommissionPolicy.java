package com.example.bank;

import com.example.bank.domain.CommissionPolicy;

public class FixedCommissionPolicy implements CommissionPolicy {
    private final double fee;

    public FixedCommissionPolicy(double fee) {
        this.fee = fee;
    }

    @Override
    public double calculate(double amount) {
        return fee;
    }
}
