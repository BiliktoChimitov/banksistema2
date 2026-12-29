package com.example.bank.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TransferRequest(
        @NotBlank String fromId,
        @NotBlank String toId,
        @Positive double amount) {
}
