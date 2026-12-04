package com.example.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        // Инициализируем сервис без комиссии для базовых тестов
        transferService = new TransferService(new NoCommission(), new FakeNotificationService());
    }

    // --- Обязательные тесты из задания ---

    @Test
    void successfulTransferChangesBothBalances() {
        // Arrange
        DebitAccount from = new DebitAccount("1", "A", 1000);
        DebitAccount to = new DebitAccount("2", "B", 500);

        // Act
        boolean result = transferService.transfer(from, to, 300);

        // Assert
        assertTrue(result);
        assertEquals(700.0, from.getBalance());
        assertEquals(800.0, to.getBalance());
    }

    @Test
    void failedTransferDoesNotChangeBalances() {
        DebitAccount from = new DebitAccount("1", "A", 100);
        DebitAccount to = new DebitAccount("2", "B", 500);

        boolean result = transferService.transfer(from, to, 300);

        assertFalse(result);
        assertEquals(100.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    @Test
    void cannotTransferNegativeAmount() {
        DebitAccount from = new DebitAccount("1", "A", 1000);
        DebitAccount to = new DebitAccount("2", "B", 500);
        assertFalse(transferService.transfer(from, to, -100));
    }

    @Test
    void cannotTransferZeroAmount() {
        DebitAccount from = new DebitAccount("1", "A", 1000);
        DebitAccount to = new DebitAccount("2", "B", 500);
        assertFalse(transferService.transfer(from, to, 0));
    }

    @Test
    void cannotTransferMoneyToSelf() {
        DebitAccount acc = new DebitAccount("1", "A", 1000);
        assertFalse(transferService.transfer(acc, acc, 100));
    }

    @Test
    void commissionIsWithdrawnFromSender() {
        // Меняем сервис на тот, что с комиссией 1%
        transferService = new TransferService(new PercentCommission(1), new FakeNotificationService());

        // ВАЖНО: Даем 1100, чтобы хватило на перевод 1000 + комиссию 10
        DebitAccount from = new DebitAccount("1", "Биликто", 1100);
        DebitAccount to = new DebitAccount("2", "Иван", 500);

        assertTrue(transferService.transfer(from, to, 1000));

        // Списалось 1000 + 10 (1%) = 1010.
        // Было 1100 -> Осталось 90.0.
        assertEquals(90.0, from.getBalance());
    }

    @Test
    void receiverGetsExactAmount() {
        transferService = new TransferService(new PercentCommission(10), new FakeNotificationService());
        DebitAccount from = new DebitAccount("1", "Биликто", 1000);
        DebitAccount to = new DebitAccount("2", "Иван", 500);

        assertTrue(transferService.transfer(from, to, 100));
        // Получил ровно 100 (без учета комиссии 10%)
        assertEquals(600.0, to.getBalance());
    }

    @Test
    void transferFailsIfNotEnoughMoneyWithCommission() {
        transferService = new TransferService(new PercentCommission(10), new FakeNotificationService());
        DebitAccount from = new DebitAccount("1", "Биликто", 100);
        DebitAccount to = new DebitAccount("2", "Иван", 500);

        // Пытаемся перевести 100. Комиссия 10. Итого 110. Но на счету 100.
        assertFalse(transferService.transfer(from, to, 100));
        assertEquals(100.0, from.getBalance());
        assertEquals(500.0, to.getBalance());
    }

    // --- Проверка переводов между разными типами счетов ---

    @Test
    void debitToDebitTransfer() {
        DebitAccount from = new DebitAccount("1", "Биликто", 1000);
        DebitAccount to = new DebitAccount("2", "Иван", 0);
        assertTrue(transferService.transfer(from, to, 100));
    }

    @Test
    void debitToSavingsTransfer() {
        DebitAccount from = new DebitAccount("1", "Биликто", 1000);
        SavingsAccount to = new SavingsAccount("2", "Иван", 500, 100);
        assertTrue(transferService.transfer(from, to, 200));
    }

    @Test
    void creditToDebitTransfer() {
        CreditAccount from = new CreditAccount("1", "Мария", 0, 1000);
        DebitAccount to = new DebitAccount("2", "Биликто", 0);
        assertTrue(transferService.transfer(from, to, 500));
    }

    @Test
    void savingsToDebitTransfer() {
        SavingsAccount from = new SavingsAccount("1", "Иван", 1000, 100);
        DebitAccount to = new DebitAccount("2", "Биликто", 0);
        assertTrue(transferService.transfer(from, to, 500));
    }
}