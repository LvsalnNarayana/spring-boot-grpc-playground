package com.playground.spring_boot_grpc_service_a.service;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class BaseService {

    public void requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    public void applyStringUpdate(String newValue, Consumer<String> setter, Supplier<String> currentGetter, AtomicBoolean changed) {

        if (newValue == null) {
            return;
        }

        String cleaned = newValue.trim();
        if (cleaned.isEmpty()) {
            return;
        }

        String current = currentGetter.get();
        if (cleaned.equals(current)) {
            return;
        }

        setter.accept(cleaned);
        changed.set(true);
    }

    public record FieldUpdate<T>(T value, Consumer<T> setter) {

    }
}
