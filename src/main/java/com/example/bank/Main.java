package com.example.bank;

import com.example.bank.adapters.ConsoleNotificationAdapter;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.InsufficientFundsException;
import com.example.bank.domain.SavingsAccount;
import com.example.bank.domain.Transaction;
import com.example.bank.domain.TransactionStatus;
import com.example.bank.domain.TransactionType;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();

        // Создаем счета (номера теперь ровно из 10 цифр)
        DebitAccount debit = new DebitAccount(new AccountNumber("1234567890"), "Биликто", 1000);
        SavingsAccount savings = new SavingsAccount(new AccountNumber("0987654321"), "Иван", 5000, 1000);
        CreditAccount credit = new CreditAccount(new AccountNumber("1122334455"), "Мария", 0, 5000);

        bank.addAccount(debit);
        bank.addAccount(savings);
        bank.addAccount(credit);

        // Операции по счетам
        System.out.println("Дебетовый счет (Биликто):");
        debit.withdraw(500);
        System.out.println("Баланс после снятия 500: " + debit.getBalance());

        System.out.println("\nСберегательный счет (Иван, мин. остаток 1000):");
        savings.withdraw(4000);
        System.out.println("Баланс после снятия 4000: " + savings.getBalance());

        System.out.println("\nКредитный счет (Мария, лимит 5000):");
        credit.withdraw(4000);
        System.out.println("Баланс после снятия 4000: " + credit.getBalance());

        // Переводы
        System.out.println("\n--- ТЕСТ 1: Без комиссии (с уведомлением) ---");
        BlockedAccountRegistry blockedAccounts = new BlockedAccountRegistry();
        TransactionJournal journal = new TransactionJournal();
        TransferService noCommService = new TransferService(
                new NoCommission(),
                new ConsoleNotificationAdapter(),
                blockedAccounts,
                journal
        );
        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        try {
            noCommService.transfer(debit, savings, 200);
            System.out.println("Transfer completed");
        } catch (InsufficientFundsException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());

        System.out.println("\n--- ТЕСТ 2: С комиссией 1% (с уведомлением) ---");
        TransferService percentService = new TransferService(
                new PercentCommission(1),
                new ConsoleNotificationAdapter(),
                blockedAccounts,
                journal
        );
        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        try {
            percentService.transfer(debit, savings, 1000);
            System.out.println("Transfer completed");
        } catch (InsufficientFundsException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());

        // Этап 7: Проверка Transaction
        Transaction tx1 = new Transaction(
                1L,
                TransactionType.DEPOSIT,
                new AccountNumber("1234567890"),
                5000,
                TransactionStatus.SUCCESS
        );
        System.out.println(tx1);

        Transaction tx2 = new Transaction(
                2L,
                TransactionType.WITHDRAWAL,
                new AccountNumber("0987654321"),
                200,
                TransactionStatus.REJECTED
        );
        System.out.println(tx2);

        // --- Ответы на вопросы (10 октября) ---

        // Вопрос: Почему Map<ID, T> отражает смысл Repository лучше, чем List<T>?
        // Ответ: в репозитории у каждой сущности есть уникальный ID. Map хранит пары
        // "ID -> объект", поэтому сразу понятно, что доступ идет по ключу, и не нужно
        // вручную следить за дублями, как в List.

        // Вопрос: Почему повторный put() с тем же ключом не добавляет второй элемент?
        // Ответ: в Map ключи уникальны. put() с уже существующим ключом заменяет старое
        // значение новым, а размер Map не меняется.

        // Вопрос: Почему поиск через List был O(n), а HashMap.get() обычно expected O(1)?
        // Ответ: List приходится перебирать по одному элементу, поэтому время зависит от
        // размера списка. HashMap по hashCode ключа сразу находит нужную корзину, поэтому
        // в среднем поиск занимает постоянное время.

        // Вопрос: Почему findAll() лучше не возвращать внутреннюю коллекцию напрямую?
        // Ответ: если вернуть саму коллекцию, снаружи можно будет менять данные репозитория
        // в обход save() и deleteById(). Поэтому возвращаем новый ArrayList.
    }
}