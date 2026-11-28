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
        System.out.println("\nПеревод 200 от Билыкто к Ивану:");
        TransferService transferService = new TransferService();
        boolean ok = transferService.transfer(debit, savings, 200);
        System.out.println("Результат: " + ok);
        System.out.println("Билыкто: " + debit.getBalance() + " | Иван: " + savings.getBalance());
    }
}