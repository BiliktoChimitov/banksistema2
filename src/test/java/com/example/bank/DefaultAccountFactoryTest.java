package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.CreditAccount;
import com.example.bank.domain.DebitAccount;
import com.example.bank.domain.SavingsAccount;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultAccountFactoryTest {

    private final AccountFactory factory = new DefaultAccountFactory();

    @Test
    void createsDebitAccount() {
        BankAccount account = factory.create(AccountType.DEBIT, new AccountNumber("1111111111"), "Иван", 500);

        assertInstanceOf(DebitAccount.class, account);
        assertEquals(500.0, account.getBalance());
        assertEquals("Иван", account.getOwner());
    }

    @Test
    void createsSavingsAccountWithMinimumBalance() {
        BankAccount account = factory.create(AccountType.SAVINGS, new AccountNumber("2222222222"), "Петр", 2000);

        SavingsAccount savings = assertInstanceOf(SavingsAccount.class, account);
        assertEquals(1000.0, savings.getMinimumBalance());
    }

    @Test
    void createsCreditAccountWithCreditLimit() {
        BankAccount account = factory.create(AccountType.CREDIT, new AccountNumber("3333333333"), "Мария", 0);

        CreditAccount credit = assertInstanceOf(CreditAccount.class, account);
        assertEquals(50_000.0, credit.getCreditLimit());
    }
}
