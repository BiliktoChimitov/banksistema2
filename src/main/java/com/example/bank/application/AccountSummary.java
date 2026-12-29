package com.example.bank.application;

import com.example.bank.domain.AccountNumber;

public record AccountSummary(
        AccountNumber number,
        String type,
        double balance) {
}
