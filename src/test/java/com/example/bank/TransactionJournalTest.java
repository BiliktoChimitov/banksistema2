package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;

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
    void findByAccountReturnsOnlyItsTransactions() {
        TransactionJournal journal = new TransactionJournal();
        AccountNumber first = new AccountNumber("1111111111");
        AccountNumber second = new AccountNumber("2222222222");
        Transaction firstTx = new Transaction(1L, TransactionType.TRANSFER, first, 100, TransactionStatus.SUCCESS);
        Transaction otherTx = new Transaction(2L, TransactionType.TRANSFER, second, 200, TransactionStatus.SUCCESS);
        Transaction secondFirstTx = new Transaction(3L, TransactionType.DEPOSIT, first, 300, TransactionStatus.SUCCESS);
        journal.add(firstTx);
        journal.add(otherTx);
        journal.add(secondFirstTx);

        assertEquals(List.of(firstTx, secondFirstTx), journal.findByAccount(first));
    }

    @Test
    void findByAccountMatchesEqualAccountNumbers() {
        TransactionJournal journal = new TransactionJournal();
        AccountNumber stored = new AccountNumber("1111111111");
        AccountNumber lookup = new AccountNumber("1111111111");
        journal.add(new Transaction(1L, TransactionType.TRANSFER, stored, 100, TransactionStatus.SUCCESS));

        assertEquals(1, journal.findByAccount(lookup).size());
    }

    @Test
    void findByAccountReturnsEmptyListForUnknownAccount() {
        TransactionJournal journal = new TransactionJournal();

        assertTrue(journal.findByAccount(new AccountNumber("0000000009")).isEmpty());
    }

    @Test
    void transactionIsVisibleInBothJournalAndIndex() {
        TransactionJournal journal = new TransactionJournal();
        AccountNumber number = new AccountNumber("1111111111");
        Transaction tx = new Transaction(1L, TransactionType.TRANSFER, number, 100, TransactionStatus.SUCCESS);

        journal.add(tx);

        assertEquals(1, journal.size());
        assertEquals(List.of(tx), journal.findAll());
        assertEquals(List.of(tx), journal.findByAccount(number));
    }

    @Test
    void removeRejectedAlsoUpdatesIndex() {
        TransactionJournal journal = new TransactionJournal();
        AccountNumber number = new AccountNumber("1111111111");
        Transaction success = new Transaction(1L, TransactionType.TRANSFER, number, 100, TransactionStatus.SUCCESS);
        Transaction rejected = new Transaction(2L, TransactionType.TRANSFER, number, 200, TransactionStatus.REJECTED);
        journal.add(success);
        journal.add(rejected);

        journal.removeRejected();

        assertEquals(List.of(success), journal.findByAccount(number));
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
