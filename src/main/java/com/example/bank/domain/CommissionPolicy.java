package com.example.bank.domain;

public interface CommissionPolicy {
    double calculate(double amount);
}