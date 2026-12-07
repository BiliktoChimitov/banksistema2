package com.example.bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IdentifiableTest {

    @Test
    void bankAccountExposesItsNumberAsId() {
        AccountNumber number = new AccountNumber("1234567890");
        BankAccount account = new DebitAccount(number, "Чимитов Биликто Гармаевич", 1000);

        assertEquals(number, account.getId());
    }

    @Test
    void transactionExposesItsId() {
        Transaction transaction = new Transaction(
                10L,
                TransactionType.TRANSFER,
                new AccountNumber("1234567890"),
                100,
                TransactionStatus.SUCCESS
        );

        assertEquals(10L, transaction.getId());
    }
}
