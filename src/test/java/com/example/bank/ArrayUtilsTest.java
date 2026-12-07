package com.example.bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArrayUtilsTest {

    @Test
    void firstReturnsFirstElement() {
        assertEquals("Java", ArrayUtils.first(new String[]{"Java", "Kotlin", "Scala"}));
    }

    @Test
    void lastReturnsLastElement() {
        assertEquals(30, ArrayUtils.last(new Integer[]{10, 20, 30}));
    }

    @Test
    void containsUsesEquals() {
        String[] values = {"Java", "Kotlin", "Scala"};
        assertTrue(ArrayUtils.contains(values, new String("Kotlin")));
        assertFalse(ArrayUtils.contains(values, "C++"));
    }

    @Test
    void firstAndLastRejectEmptyArray() {
        assertThrows(IllegalArgumentException.class, () -> ArrayUtils.first(new String[]{}));
        assertThrows(IllegalArgumentException.class, () -> ArrayUtils.last(new String[]{}));
    }
}
