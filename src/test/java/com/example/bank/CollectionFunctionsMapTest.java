package com.example.bank;

import com.example.bank.application.AccountSummary;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionFunctionsMapTest {

    private List<BankAccount> accounts() {
        return List.of(
                new DebitAccount(new AccountNumber("1111111111"), "Чимитов Биликто Гармаевич", 1000),
                new SavingsAccount(new AccountNumber("2222222222"), "Иван", 2000, 500)
        );
    }

    @Test
    void mapsAccountsToSummaries() {
        Function<BankAccount, AccountSummary> toSummary = account -> new AccountSummary(
                account.getId(),
                account.getClass().getSimpleName(),
                account.getBalance()
        );

        List<AccountSummary> summaries = CollectionFunctions.map(accounts(), toSummary);

        assertEquals(2, summaries.size());
        assertEquals(new AccountSummary(new AccountNumber("1111111111"), "DebitAccount", 1000), summaries.get(0));
        assertEquals(new AccountSummary(new AccountNumber("2222222222"), "SavingsAccount", 2000), summaries.get(1));
    }

    @Test
    void mapsAccountsToStringLabels() {
        Function<BankAccount, String> label = account -> account.getId() + " : " + account.getBalance();

        List<String> labels = CollectionFunctions.map(accounts(), label);

        assertEquals(2, labels.size());
        assertEquals("AccountNumber[value=1111111111] : 1000.0", labels.get(0));
        assertEquals("AccountNumber[value=2222222222] : 2000.0", labels.get(1));
    }

    @Test
    void emptySourceGivesEmptyResult() {
        assertTrue(CollectionFunctions.map(List.<BankAccount>of(), BankAccount::getBalance).isEmpty());
    }
}
