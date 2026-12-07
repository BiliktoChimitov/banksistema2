package com.example.bank;

import java.util.List;

public final class AccountUtils {

    private AccountUtils() {
    }

    public static double totalBalance(List<? extends BankAccount> accounts) {
        double total = 0;
        for (BankAccount account : accounts) {
            total += account.getBalance();
        }
        return total;
        // accounts.add(new DebitAccount(...)) здесь запрещён компилятором:
        // фактический список может быть List<SavingsAccount>, и DebitAccount
        // в него не поместится. Producer Extends: список только производит значения.
    }

    public static void addDemoDebitAccounts(List<? super DebitAccount> target) {
        target.add(new DebitAccount(new AccountNumber("9000000001"), "Чимитов Биликто Гармаевич", 1000));
        target.add(new DebitAccount(new AccountNumber("9000000002"), "Чимитов Биликто Гармаевич", 2000));
        // target.get(0) вернёт только Object: фактический список может быть List<Object>.
        // Consumer Super: список принимает наши значения.
    }

    // <T> — параметр типа метода; source производит T (? extends T),
    // target принимает T (? super T).
    public static <T> void copy(List<? extends T> source, List<? super T> target) {
        for (T value : source) {
            target.add(value);
        }
    }

    public static <T extends BankAccount> T richest(List<T> accounts) {
        if (accounts.isEmpty()) {
            throw new IllegalArgumentException("Accounts must not be empty");
        }
        T richest = accounts.get(0);
        for (T account : accounts) {
            // При равных балансах остаётся первый найденный счёт
            if (account.getBalance() > richest.getBalance()) {
                richest = account;
            }
        }
        return richest;
    }
}
