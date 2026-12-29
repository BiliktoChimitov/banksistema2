package com.example.bank;

import com.example.bank.domain.CommissionPolicy;

public class ProgressiveCommissionPolicy implements CommissionPolicy {
    private final double threshold;
    private final double rate;

    public ProgressiveCommissionPolicy(double threshold, double rate) {
        this.threshold = threshold;
        this.rate = rate;
    }

    @Override
    public double calculate(double amount) {
        return amount > threshold ? amount * rate : 0;
    }
}
