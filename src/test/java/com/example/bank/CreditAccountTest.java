package com.example.bank;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditAccountTest {

    @Test
    void withdrawWithinCreditLimit() {
        CreditAccount acc = new CreditAccount("C1", "Charlie", 1000, 5000);
        // баланс 1000, лимит 5000. Снимаем 4000. Итог: -3000 (что не меньше -5000)
        assertTrue(acc.withdraw(4000));
        assertEquals(-3000, acc.getBalance(), 0.0001);
    }

    @Test
    void withdrawExceedingCreditLimitFails() {
        CreditAccount acc = new CreditAccount("C2", "Charlie", 1000, 5000);
        acc.withdraw(4000); // баланс стал -3000
        // Пытаемся снять ещё 3000. Итог был бы -6000, а лимит -5000. Отказ.
        assertFalse(acc.withdraw(3000));
        assertEquals(-3000, acc.getBalance(), 0.0001);
    }

    @Test
    void withdrawExactlyToCreditLimit() {
        CreditAccount acc = new CreditAccount("C3", "Charlie", 1000, 5000);
        // Баланс 1000. Снимаем 6000. Итог: -5000 (ровно по лимиту). Должно пройти.
        assertTrue(acc.withdraw(6000));
        assertEquals(-5000, acc.getBalance(), 0.0001);
    }

    @Test
    void depositIncreasesBalance() {
        CreditAccount acc = new CreditAccount("C4", "Charlie", -3000, 5000);
        acc.deposit(2000);
        assertEquals(-1000, acc.getBalance(), 0.0001);
    }
}