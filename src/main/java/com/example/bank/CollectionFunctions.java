package com.example.bank;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class CollectionFunctions {

    private CollectionFunctions() {
    }

    public static <T, R> List<R> map(
            List<T> source,
            Function<? super T, ? extends R> mapper) {
        List<R> result = new ArrayList<>();
        for (T value : source) {
            result.add(mapper.apply(value));
        }
        return result;
    }
}
