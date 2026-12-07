package com.example.bank;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TypeErasureTest {

    @Test
    void typeParametersAreErasedAtRuntime() {
        List<String> strings = new ArrayList<>();
        List<Integer> numbers = new ArrayList<>();

        System.out.println(strings.getClass());
        System.out.println(numbers.getClass());
        System.out.println(strings.getClass() == numbers.getClass());

        // На runtime оба списка — один и тот же класс ArrayList
        assertTrue(strings.getClass() == numbers.getClass());
    }
}
