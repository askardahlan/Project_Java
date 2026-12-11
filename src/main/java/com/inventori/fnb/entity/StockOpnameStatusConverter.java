package com.inventori.fnb.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Locale;

@Converter
public class StockOpnameStatusConverter implements AttributeConverter<StockOpname.Status, String> {
    @Override
    public String convertToDatabaseColumn(StockOpname.Status status) {
        return status == null ? null : status.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public StockOpname.Status convertToEntityAttribute(String value) {
        return value == null ? null : StockOpname.Status.valueOf(value.toUpperCase(Locale.ROOT));
    }
}