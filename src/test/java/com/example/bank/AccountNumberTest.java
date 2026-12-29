package com.example.bank;

import com.example.bank.domain.AccountNumber;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountNumberTest {

    @Test
    void validNumberIsCreated() {
        AccountNumber number = new AccountNumber("1234567890");
        assertEquals("1234567890", number.value());
    }

    @Test
    void nullNumberIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber(null));
    }

    @Test
    void emptyStringIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber(""));
    }

    @Test
    void shortNumberIsRejected() {
        // 9 цифр
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber("123456789"));
    }

    @Test
    void longNumberIsRejected() {
        // 11 цифр
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber("12345678901"));
    }

    @Test
    void lettersInsideNumberAreRejected() {
        // Буква внутри номера
        assertThrows(IllegalArgumentException.class, () -> new AccountNumber("12345a7890"));
    }
}