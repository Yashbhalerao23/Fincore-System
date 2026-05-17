package com.example.FinCoreSystem.Enum;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum Status {
    ACTIVE,
    INACTIVE;

    @JsonCreator
    public static Status fromString(String value) {
        if (value == null) return null;
        try {
            return Status.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid Status value: " + value + ". Expected ACTIVE or INACTIVE.");
        }
    }

    @JsonValue
    public String toJson() {
        return name();
    }
}
