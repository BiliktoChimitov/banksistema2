package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionStatisticsTest {

    private final TransactionStatistics statistics = new TransactionStatistics();

    private Transaction transaction(String account, double amount, long id) {
        return new Transaction(
                id,
                TransactionType.TRANSFER,
                new AccountNumber(account),
                amount,
                TransactionStatus.SUCCESS
        );
    }

    @Test
    void emptyJournalGivesEmptyMaps() {
        assertTrue(statistics.countByAccount(List.of()).isEmpty());
        assertTrue(statistics.totalAmountByAccount(List.of()).isEmpty());
    }

    @Test
    void oneAccountIsCounted() {
        List<Transaction> transactions = List.of(transaction("1111111111", 100, 1L));

        assertEquals(Map.of(new AccountNumber("1111111111"), 1), statistics.countByAccount(transactions));
        assertEquals(Map.of(new AccountNumber("1111111111"), 100.0), statistics.totalAmountByAccount(transactions));
    }

    @Test
    void severalAccountsAreSeparated() {
        List<Transaction> transactions = List.of(
                transaction("1111111111", 100, 1L),
                transaction("2222222222", 200, 2L)
        );

        assertEquals(1, statistics.countByAccount(transactions).get(new AccountNumber("1111111111")));
        assertEquals(1, statistics.countByAccount(transactions).get(new AccountNumber("2222222222")));
        assertEquals(200.0, statistics.totalAmountByAccount(transactions).get(new AccountNumber("2222222222")));
    }

    @Test
    void severalOperationsOfOneAccountAreAggregated() {
        List<Transaction> transactions = List.of(
                transaction("1111111111", 100, 1L),
                transaction("1111111111", 250, 2L),
                transaction("1111111111", 50, 3L)
        );

        assertEquals(3, statistics.countByAccount(transactions).get(new AccountNumber("1111111111")));
        assertEquals(400.0, statistics.totalAmountByAccount(transactions).get(new AccountNumber("1111111111")));
    }

    @Test
    void equalAccountNumbersAreAggregatedIntoOneEntry() {
        List<Transaction> transactions = List.of(
                transaction("1111111111", 100, 1L),
                transaction("1111111111", 200, 2L)
        );

        Map<AccountNumber, Integer> counts = statistics.countByAccount(transactions);

        assertEquals(1, counts.size());
        assertEquals(2, counts.get(new AccountNumber("1111111111")));
    }
}
