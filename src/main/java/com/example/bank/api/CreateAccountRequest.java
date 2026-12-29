package com.example.bank.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank @Pattern(regexp = "DEBIT|SAVINGS|CREDIT") String type,
        @NotBlank String number,
        @NotBlank @Size(max = 100) String owner,
        @PositiveOrZero double balance,
        @PositiveOrZero double limit) {
}
