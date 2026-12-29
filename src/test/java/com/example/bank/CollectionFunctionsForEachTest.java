package com.example.bank;

import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.BankAccount;
import com.example.bank.domain.DebitAccount;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionFunctionsForEachTest {

    @Test
    void appliesActionToEveryElement() {
        List<String> source = List.of("a", "b", "c");
        List<String> visited = new ArrayList<>();

        CollectionFunctions.forEach(source, visited::add);

        assertEquals(source, visited);
    }

    @Test
    void acceptsConsumerOfSupertype() {
        List<DebitAccount> accounts = List.of(
                new DebitAccount(new AccountNumber("1111111111"), "Чимитов Биликто Гармаевич", 1000),
                new DebitAccount(new AccountNumber("2222222222"), "Иван", 2000)
        );
        List<BankAccount> visited = new ArrayList<>();

        CollectionFunctions.forEach(accounts, visited::add);

        assertEquals(2, visited.size());
    }

    @Test
    void emptyListDoesNothing() {
        List<String> visited = new ArrayList<>();

        CollectionFunctions.forEach(List.<String>of(), visited::add);

        assertTrue(visited.isEmpty());
    }
}
