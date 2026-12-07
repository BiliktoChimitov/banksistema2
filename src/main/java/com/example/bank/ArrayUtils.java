package com.example.bank;

import java.util.Objects;

public final class ArrayUtils {

    private ArrayUtils() {
    }

    public static <T> T first(T[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Array must not be empty");
        }
        return values[0];
    }

    public static <T> T last(T[] values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("Array must not be empty");
        }
        return values[values.length - 1];
    }

    public static <T> boolean contains(T[] values, T target) {
        for (T value : values) {
            if (Objects.equals(value, target)) {
                return true;
            }
        }
        return false;
    }
}
