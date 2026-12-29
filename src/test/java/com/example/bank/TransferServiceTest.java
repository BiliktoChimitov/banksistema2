package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.InsufficientFundsException;
import com.example.bank.domain.SavingsAccount;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    private TransferService transferService;
    private BlockedAccountRegistry blockedAccounts;
    private TransactionJournal journal;

    @BeforeEach
    void setUp() {
        blockedAccounts = new BlockedAccountRegistry();
        journal = new TransactionJournal();
        transferService = new TransferService(new NoCommission(), new FakeNotificationService(), blockedAccounts, journal);
    }

    @Test
    void successfulTransferChangesBothBalances() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 500);
        assertDoesNotThrow(() -> transferService.transfer(from, to, 300));
        assertEquals(700.0, from.getBalance());
        assertEquals(800.0, to.getBalance());
    }

    @Test
    void successfulTransferIsRecordedInJournal() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 500);

        transferService.transfer(from, to, 300);

        assertEquals(1, journal.size());
        Transaction recorded = journal.findAll().get(0);
        assertEquals(TransactionType.TRANSFER, recorded.type());
        assertEquals(from.getNumber(), recorded.account());
        assertEquals(300.0, recorded.amount());
        assertEquals(TransactionStatus.SUCCESS, recorded.status());
    }

    @Test
    void failedTransferDoesNotChangeBalances() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 2000);

        assertThrows(
                InsufficientFundsException.class,
                () -> transferService.transfer(from, to, 5000)
        );

        assertEquals(1000.0, from.getBalance());
        assertEquals(2000.0, to.getBalance());
    }

    @Test
    void negativeTransferThrowsException() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 500);
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(from, to, -100));
    }

    @Test
    void zeroTransferThrowsException() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 500);
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(from, to, 0));
    }

    @Test
    void transferToSameAccountThrowsException() {
        DebitAccount acc = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(acc, acc, 100));
    }

    @Test
    void commissionIsWithdrawnFromSender() {
        transferService = new TransferService(new PercentCommission(1), new FakeNotificationService(), blockedAccounts, journal);
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1100);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);

        assertDoesNotThrow(() -> transferService.transfer(from, to, 1000));
        assertEquals(90.0, from.getBalance());
    }

    @Test
    void receiverGetsExactAmount() {
        transferService = new TransferService(new PercentCommission(10), new FakeNotificationService(), blockedAccounts, journal);
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);

        assertDoesNotThrow(() -> transferService.transfer(from, to, 100));
        assertEquals(600.0, to.getBalance());
    }

    @Test
    void transferWithoutEnoughMoneyThrowsException() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 2000);

        InsufficientFundsException ex = assertThrows(
                InsufficientFundsException.class,
                () -> transferService.transfer(from, to, 5000)
        );
        assertEquals("Insufficient funds", ex.getMessage());
    }

    @Test
    void transferOverLimitThrowsException() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 100_000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 0);

        assertThrows(
                TransferLimitExceededException.class,
                () -> transferService.transfer(from, to, 50_001)
        );
        assertEquals(100_000.0, from.getBalance());
        assertEquals(0.0, to.getBalance());
    }

    @Test
    void transferFailsIfNotEnoughMoneyWithCommission() {
        transferService = new TransferService(new PercentCommission(10), new FakeNotificationService(), blockedAccounts, journal);
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 100);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 500);

        assertThrows(InsufficientFundsException.class, () -> transferService.transfer(from, to, 100));
        assertEquals(100.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void debitToDebitTransfer() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "Иван", 0);
        assertDoesNotThrow(() -> transferService.transfer(from, to, 100));
    }

    @Test
    void debitToSavingsTransfer() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "Биликто", 1000);
        SavingsAccount to = new SavingsAccount(new AccountNumber("2222222222"), "Иван", 500, 100);
        assertDoesNotThrow(() -> transferService.transfer(from, to, 200));
    }

    @Test
    void creditToDebitTransfer() {
        CreditAccount from = new CreditAccount(new AccountNumber("1111111111"), "Мария", 0, 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "Биликто", 0);
        assertDoesNotThrow(() -> transferService.transfer(from, to, 500));
    }

    @Test
    void savingsToDebitTransfer() {
        SavingsAccount from = new SavingsAccount(new AccountNumber("1111111111"), "Иван", 1000, 100);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "Биликто", 0);
        assertDoesNotThrow(() -> transferService.transfer(from, to, 500));
    }

    @Test
    void transferFromBlockedAccountThrowsException() {
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 500);
        blockedAccounts.block(from.getNumber());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> transferService.transfer(from, to, 100)
        );
        assertEquals("Source account is blocked", ex.getMessage());
    }

    @Test
    void blockedTransferDoesNotChangeBalancesOrSendNotification() {
        FakeNotificationService notifications = new FakeNotificationService();
        TransferService service = new TransferService(new NoCommission(), notifications, blockedAccounts, journal);
        DebitAccount from = new DebitAccount(new AccountNumber("1111111111"), "A", 1000);
        DebitAccount to = new DebitAccount(new AccountNumber("2222222222"), "B", 500);
        blockedAccounts.block(from.getNumber());

        assertThrows(IllegalStateException.class, () -> service.transfer(from, to, 100));

        assertEquals(1000.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
        assertEquals(0, notifications.getNotificationCount());
    }
}