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

        // 3. Перевод
        System.out.println("\nПеревод 200 от Биликто к Ивану:");
        bank.transfer("D1", "S1", 200);
        System.out.println("Биликто: " + debit.getBalance() + " | Иван: " + savings.getBalance());

        // 3. Перевод
        // --- ТЕСТ 1: Без комиссии ---
        System.out.println("\n--- Тест перевода БЕЗ комиссии ---");
        TransferService noCommService = new TransferService(new NoCommission());
        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        boolean ok1 = noCommService.transfer(debit, savings, 200);
        System.out.println("Перевод 200: " + ok1);
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());


        // --- ТЕСТ 2: С комиссией 1% ---
        System.out.println("\n--- Тест перевода С КОМИССИЕЙ 1% ---");
        TransferService percentService = new TransferService(new PercentCommission(1));
        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        // Переводим 1000. Комиссия 1% = 10. Итого должно списаться 1010.
        boolean ok2 = percentService.transfer(debit, savings, 1000);
        System.out.println("Перевод 1000 (с комиссией 10): " + ok2);
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());

        // --- ТЕСТ 3: Успешный перевод С КОМИССИЕЙ 1% ---
        System.out.println("\n--- Тест 3: Успешный перевод с комиссией ---");
        // Для этого теста дадим Билыкто 1000 рублей (или переведем с другого счета)
        // Предположим, у нас есть счет credit с балансом 0, переведем с него 1000 на debit
        noCommService.transfer(credit, debit, 1000);

        System.out.println("До перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
        // Теперь у Билыкто 1100. Переводим 1000. Комиссия 10. Спишется 1010.
        boolean ok3 = percentService.transfer(debit, savings, 1000);
        System.out.println("Перевод 1000 (с комиссией 10): " + ok3);
        System.out.println("После перевода: Биликто = " + debit.getBalance() + ", Иван = " + savings.getBalance());
    }
}