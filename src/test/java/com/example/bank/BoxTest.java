package com.example.bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void storesStringWithoutCast() {
        Box<String> text = new Box<>();
        text.set("Java");
        String s = text.get();
        assertEquals("Java", s);
    }

    @Test
    void storesIntegerWithoutCast() {
        Box<Integer> number = new Box<>();
        number.set(42);
        Integer n = number.get();
        assertEquals(42, n);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Test
    void rawBoxStillFailsAtRuntimeWithClassCastException() {
        // Небезопасный сценарий из задания: компилируется, но падает во время выполнения
        Box box = new Box();
        box.set(123);
        assertThrows(ClassCastException.class, () -> {
            String value = (String) box.get();
        });
    }
}
