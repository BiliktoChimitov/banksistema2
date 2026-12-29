package com.example.bank;

import com.example.bank.domain.AccountNumber;

public record TransferRequest(
        AccountNumber from,
        AccountNumber to,
        double amount) {
}
