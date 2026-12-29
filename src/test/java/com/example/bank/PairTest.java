package com.example.bank;

import com.example.bank.domain.AccountNumber;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PairTest {

    @Test
    void pairOfStringAndInteger() {
        Pair<String, Integer> age = new Pair<>("Иван", 20);
        assertEquals("Иван", age.key());
        assertEquals(20, age.value());
    }

    @Test
    void pairOfAccountNumberAndString() {
        AccountNumber accountNumber = new AccountNumber("1234567890");
        Pair<AccountNumber, String> owner = new Pair<>(accountNumber, "Чимитов Биликто Гармаевич");
        assertEquals(accountNumber, owner.key());
        assertEquals("Чимитов Биликто Гармаевич", owner.value());
    }
}
