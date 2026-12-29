package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransferEventPublisherTest {

    private static Transaction transfer(long id) {
        return new Transaction(id, TransactionType.TRANSFER, new AccountNumber("1111111111"),
                100, TransactionStatus.SUCCESS);
    }

    @Test
    void everySubscriberReceivesPublishedTransaction() {
        TransferEventPublisher publisher = new TransferEventPublisher();
        List<Transaction> first = new ArrayList<>();
        List<Transaction> second = new ArrayList<>();
        publisher.subscribe(first::add);
        publisher.subscribe(second::add);
        Transaction tx = transfer(1);

        publisher.publish(tx);

        assertEquals(List.of(tx), first);
        assertEquals(List.of(tx), second);
    }

    @Test
    void publishWithoutSubscribersDoesNothing() {
        TransferEventPublisher publisher = new TransferEventPublisher();

        assertDoesNotThrow(() -> publisher.publish(transfer(1)));
    }
}
