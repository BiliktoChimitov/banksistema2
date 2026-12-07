package com.example.bank;

public record TransferRequest(
        AccountNumber from,
        AccountNumber to,
        double amount) {
}
