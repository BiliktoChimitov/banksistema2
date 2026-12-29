package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TransactionJournal {

    private final List<Transaction> transactions = new ArrayList<>();
    private TransactionIndex index = new TransactionIndex();

    public void add(Transaction transaction) {
        transactions.add(transaction);
        index.add(transaction);
    }

    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    public int size() {
        return transactions.size();
    }

    public List<Transaction> findByAccount(AccountNumber number) {
        return index.findByAccount(number);
    }

    // Вариант с for-each и transactions.remove(tx) бросил бы
    // ConcurrentModificationException, поэтому удаляем через Iterator.
    public void removeRejected() {
        Iterator<Transaction> iterator = transactions.iterator();
        boolean removed = false;
        while (iterator.hasNext()) {
            Transaction tx = iterator.next();
            if (tx.status() == TransactionStatus.REJECTED) {
                iterator.remove();
                removed = true;
            }
        }
        if (removed) {
            rebuildIndex();
        }
    }

    private void rebuildIndex() {
        index = new TransactionIndex();
        for (Transaction tx : transactions) {
            index.add(tx);
        }
    }
}
