package com.example.bank;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionJournalTest {

    private Transaction transaction(long id, TransactionStatus status) {
        return new Transaction(
                id,
                TransactionType.TRANSFER,
                new AccountNumber("0000000001"),
                500,
                status
        );
    }

    @Test
    void transactionsAreKeptInInsertionOrder() {
        TransactionJournal journal = new TransactionJournal();
        Transaction first = transaction(1L, TransactionStatus.SUCCESS);
        Transaction second = transaction(2L, TransactionStatus.REJECTED);
        Transaction third = transaction(3L, TransactionStatus.SUCCESS);

        journal.add(first);
        journal.add(second);
        journal.add(third);

        assertEquals(List.of(first, second, third), journal.findAll());
    }

    @Test
    void identicalTransactionsCanCoexist() {
        TransactionJournal journal = new TransactionJournal();
        Transaction first = transaction(1L, TransactionStatus.SUCCESS);
        Transaction duplicate = transaction(1L, TransactionStatus.SUCCESS);

        journal.add(first);
        journal.add(duplicate);

        assertEquals(2, journal.size());
    }

    @Test
    void sizeMatchesNumberOfRecords() {
        TransactionJournal journal = new TransactionJournal();
        journal.add(transaction(1L, TransactionStatus.SUCCESS));
        journal.add(transaction(2L, TransactionStatus.REJECTED));

        assertEquals(2, journal.size());
    }

    @Test
    void returnedListDoesNotExposeInternalState() {
        TransactionJournal journal = new TransactionJournal();
        journal.add(transaction(1L, TransactionStatus.SUCCESS));

        List<Transaction> copy = journal.findAll();
        copy.clear();

        assertEquals(1, journal.size());
    }

    @Test
    void removesOnlyRejectedTransactions() {
        TransactionJournal journal = new TransactionJournal();
        Transaction success = transaction(1L, TransactionStatus.SUCCESS);
        Transaction rejected = transaction(2L, TransactionStatus.REJECTED);
        Transaction anotherSuccess = transaction(3L, TransactionStatus.SUCCESS);
        journal.add(success);
        journal.add(rejected);
        journal.add(anotherSuccess);

        journal.removeRejected();

        assertEquals(2, journal.size());
        assertEquals(List.of(success, anotherSuccess), journal.findAll());
    }

    @Test
    void removalWhileIteratingWithForEachFails() {
        // Ошибочный вариант из задания: удаление через for-each
        List<Transaction> list = new ArrayList<>();
        list.add(transaction(1L, TransactionStatus.REJECTED));
        list.add(transaction(2L, TransactionStatus.SUCCESS));
        list.add(transaction(3L, TransactionStatus.SUCCESS));

        assertThrows(ConcurrentModificationException.class, () -> {
            for (Transaction tx : list) {
                if (tx.status() == TransactionStatus.REJECTED) {
                    list.remove(tx);
                }
            }
        });
    }
}
