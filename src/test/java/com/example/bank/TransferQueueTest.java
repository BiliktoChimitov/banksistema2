package com.example.bank;

import com.example.bank.domain.AccountNumber;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferQueueTest {

    private TransferRequest request(String from, String to, double amount) {
        return new TransferRequest(
                new AccountNumber(from),
                new AccountNumber(to),
                amount
        );
    }

    @Test
    void nextReturnsRequestsInFifoOrder() {
        TransferQueue queue = new TransferQueue();
        TransferRequest a = request("0000000001", "0000000002", 100);
        TransferRequest b = request("0000000002", "0000000003", 200);
        TransferRequest c = request("0000000003", "0000000001", 300);
        queue.add(a);
        queue.add(b);
        queue.add(c);

        assertSame(a, queue.next());
        assertSame(b, queue.next());
        assertSame(c, queue.next());
    }

    @Test
    void peekDoesNotRemoveFirstRequest() {
        TransferQueue queue = new TransferQueue();
        TransferRequest a = request("0000000001", "0000000002", 100);
        queue.add(a);

        assertSame(a, queue.peek());
        assertEquals(1, queue.size());
        assertSame(a, queue.next());
    }

    @Test
    void nextAndPeekReturnNullForEmptyQueue() {
        TransferQueue queue = new TransferQueue();

        assertTrue(queue.isEmpty());
        assertNull(queue.next());
        assertNull(queue.peek());
    }

    @Test
    void sizeDecreasesAfterExtraction() {
        TransferQueue queue = new TransferQueue();
        queue.add(request("0000000001", "0000000002", 100));
        queue.add(request("0000000002", "0000000003", 200));

        queue.next();

        assertEquals(1, queue.size());
    }
}
