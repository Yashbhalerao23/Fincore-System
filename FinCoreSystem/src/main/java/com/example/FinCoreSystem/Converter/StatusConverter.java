package com.example.FinCoreSystem.Converter;

import com.example.FinCoreSystem.Enum.Status;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status status) {
        return status == null ? null : status.name();
    }

    @Override
    public Status convertToEntityAttribute(String value) {
        return Status.fromString(value);
    }
}
