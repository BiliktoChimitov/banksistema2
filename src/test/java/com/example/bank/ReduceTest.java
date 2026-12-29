package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReduceTest {

    @Test
    void reduceSumMatchesManualLoop() {
        List<BankAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("1111111111"), "Чимитов Биликто Гармаевич", 1000),
                new SavingsAccount(new AccountNumber("2222222222"), "Иван", 2000, 500),
                new CreditAccount(new AccountNumber("3333333333"), "Петр", 0, 5000)
        );

        double manualTotal = 0;
        for (BankAccount account : accounts) {
            manualTotal += account.getBalance();
        }

        double reducedTotal = accounts.stream()
                .map(BankAccount::getBalance)
                .reduce(0.0, Double::sum);

        assertEquals(3000.0, manualTotal);
        assertEquals(manualTotal, reducedTotal);
    }
}
