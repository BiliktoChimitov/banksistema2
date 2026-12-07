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
}
