package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionIndexTest {

    private Transaction transaction(AccountNumber account, long id) {
        return new Transaction(id, TransactionType.TRANSFER, account, 100, TransactionStatus.SUCCESS);
    }

    @Test
    void transactionCanBeFoundByEqualAccountNumber() {
        TransactionIndex index = new TransactionIndex();
        AccountNumber stored = new AccountNumber("1111111111");
        AccountNumber lookup = new AccountNumber("1111111111");

        index.add(transaction(stored, 1L));

        assertEquals(1, index.findByAccount(lookup).size());
    }

    @Test
    void findByAccountReturnsCopy() {
        TransactionIndex index = new TransactionIndex();
        AccountNumber number = new AccountNumber("1111111111");
        index.add(transaction(number, 1L));

        List<Transaction> found = index.findByAccount(number);
        found.clear();

        assertEquals(1, index.findByAccount(number).size());
    }

    @Test
    void unknownAccountReturnsEmptyList() {
        TransactionIndex index = new TransactionIndex();

        assertTrue(index.findByAccount(new AccountNumber("0000000009")).isEmpty());
    }

    @Test
    void transactionsAreSeparatedByAccount() {
        TransactionIndex index = new TransactionIndex();
        AccountNumber first = new AccountNumber("1111111111");
        AccountNumber second = new AccountNumber("2222222222");
        index.add(transaction(first, 1L));
        index.add(transaction(second, 2L));
        index.add(transaction(first, 3L));

        assertEquals(2, index.findByAccount(first).size());
        assertEquals(1, index.findByAccount(second).size());
    }
}
