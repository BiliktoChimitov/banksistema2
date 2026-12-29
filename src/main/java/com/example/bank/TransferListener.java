package com.example.bank;

import com.example.bank.domain.Transaction;

public interface TransferListener {
    void onTransferCompleted(Transaction transaction);
}
