package com.example.bank;

import com.example.bank.domain.Transaction;

import java.util.ArrayList;
import java.util.List;

public class TransferEventPublisher {

    private final List<TransferListener> listeners = new ArrayList<>();

    public void subscribe(TransferListener listener) {
        listeners.add(listener);
    }

    public void publish(Transaction transaction) {
        for (TransferListener listener : listeners) {
            listener.onTransferCompleted(transaction);
        }
    }
}
