package com.example.bank;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();

        // 1. Создаем счета
        DebitAccount debit = new DebitAccount("D1", "Биликто", 1000);
        SavingsAccount savings = new SavingsAccount("S1", "Иван", 5000, 1000);
        CreditAccount credit = new CreditAccount("C1", "Мария", 0, 5000);

        bank.addAccount(debit);
        bank.addAccount(savings);
        bank.addAccount(credit);

        // 2. Операции по счетам
        System.out.println("Дебетовый счет (Биликто):");
        debit.withdraw(500);
        System.out.println("Баланс после снятия 500: " + debit.getBalance());

        System.out.println("\nСберегательный счет (Иван, мин. остаток 1000):");
        savings.withdraw(4000);
        System.out.println("Баланс после снятия 4000: " + savings.getBalance());

        System.out.println("\nКредитный счет (Мария, лимит 5000):");
        credit.withdraw(4000);
        System.out.println("Баланс после снятия 4000: " + credit.getBalance());

        // 3. Переводы (Этап 4 и 5)
        System.out.println("\n--- ТЕСТ 1: Без комиссии (с уведомлением) ---");
        // Передаем ДВЕ зависимости: политику комиссии и сервис уведомлений
        TransferService noCommService = new TransferService(
                new NoCommission(),
                new ConsoleNotificationService()
        );
        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        boolean ok1 = noCommService.transfer(debit, savings, 200);
        System.out.println("Перевод 200: " + ok1);
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());

        System.out.println("\n--- ТЕСТ 2: С комиссией 1% (с уведомлением) ---");
        TransferService percentService = new TransferService(
                new PercentCommission(1),
                new ConsoleNotificationService()
        );
        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        // Пытаемся перевести 1000. Комиссия 1% = 10. Итого 1010.
        boolean ok2 = percentService.transfer(debit, savings, 1000);
        System.out.println("Перевод 1000 (с комиссией 10): " + ok2);
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());

        System.out.println("\n--- ТЕСТ 3: Успешный перевод с комиссией ---");
        // Пополняем счет Биликто с кредитного счета (без комиссии), чтобы хватило на перевод
        noCommService.transfer(credit, debit, 1000);

        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        boolean ok3 = percentService.transfer(debit, savings, 1000);
        System.out.println("Перевод 1000 (с комиссией 10): " + ok3);
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        DebitAccount acc1 = new DebitAccount("1234567890", "Иван", 1000);
        DebitAccount acc2 = new DebitAccount("1234567890", "Пётр", 5000);

        System.out.println("Равны ли счета? " + acc1.equals(acc2));
    }
}