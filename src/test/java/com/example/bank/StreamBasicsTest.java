package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamBasicsTest {

    @Test
    void loopAndStreamSelectSameAccounts() {
        List<BankAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("1111111111"), "Чимитов Биликто Гармаевич", 150_000),
                new DebitAccount(new AccountNumber("2222222222"), "Иван", 50_000),
                new CreditAccount(new AccountNumber("3333333333"), "Петр", 0, 200_000)
        );

        List<BankAccount> loopResult = new ArrayList<>();
        for (BankAccount account : accounts) {
            if (account.getBalance() >= 100_000) {
                loopResult.add(account);
            }
        }

        List<BankAccount> streamResult = accounts.stream()
                .filter(a -> a.getBalance() >= 100_000)
                .toList();

        assertEquals(loopResult, streamResult);
        assertEquals(1, streamResult.size());
    }
}
