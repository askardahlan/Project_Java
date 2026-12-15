package com.inventori.fnb.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public final class QuantityUnit {
    private QuantityUnit() {}

    public static String canonicalBaseUnit(String unit) {
        if (unit == null) return null;
        return switch (normalize(unit)) {
            case "kg", "kilogram", "kilograms" -> "KG";
            case "l", "lt", "liter", "litre", "liters", "litres" -> "Liter";
            case "g", "gr", "gram", "grams" -> "G";
            case "ml", "milliliter", "millilitre", "milliliters", "millilitres" -> "ML";
            case "pcs", "pc", "piece", "pieces" -> "Pcs";
            default -> unit.trim();
        };
    }

    public static String recipeUnit(String baseUnit) {
        return switch (canonicalBaseUnit(baseUnit)) {
            case "KG", "G" -> "G";
            case "Liter", "ML" -> "ML";
            default -> canonicalBaseUnit(baseUnit);
        };
    }

    public static BigDecimal recipeQuantity(BigDecimal baseQuantity, String baseUnit) {
        return switch (canonicalBaseUnit(baseUnit)) {
            case "KG", "Liter" -> baseQuantity.movePointRight(3).stripTrailingZeros();
            default -> baseQuantity.stripTrailingZeros();
        };
    }

    public static BigDecimal toBaseQuantity(BigDecimal enteredQuantity, String baseUnit) {
        BigDecimal baseQuantity = switch (canonicalBaseUnit(baseUnit)) {
            case "KG", "Liter" -> enteredQuantity.movePointLeft(3);
            case "Pcs" -> enteredQuantity.setScale(0, RoundingMode.UNNECESSARY);
            default -> enteredQuantity;
        };
        return baseQuantity.setScale(3, RoundingMode.UNNECESSARY);
    }

    public static BigDecimal toBaseQuantity(BigDecimal enteredQuantity, String enteredUnit, String baseUnit) {
        if (enteredQuantity == null || enteredUnit == null || enteredQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari nol dan satuan wajib dipilih.");
        }
        String base = canonicalBaseUnit(baseUnit);
        String input = canonicalBaseUnit(enteredUnit);
        BigDecimal baseQuantity = switch (base) {
            case "KG" -> input.equals("G") ? enteredQuantity.movePointLeft(3) : incompatibleUnit();
            case "Liter" -> input.equals("ML") ? enteredQuantity.movePointLeft(3) : incompatibleUnit();
            case "G" -> input.equals("G") ? enteredQuantity : incompatibleUnit();
            case "ML" -> input.equals("ML") ? enteredQuantity : incompatibleUnit();
            case "Pcs" -> input.equals("Pcs") ? enteredQuantity.setScale(0, RoundingMode.UNNECESSARY) : incompatibleUnit();
            default -> input.equals(base) ? enteredQuantity : incompatibleUnit();
        };
        return baseQuantity.setScale(3, RoundingMode.UNNECESSARY);
    }

    public static BigDecimal toBaseQuantity(BigDecimal enteredQuantity, String enteredUnit, String baseUnit,
                                            String conversionUnit, BigDecimal conversionFactor) {
        if (enteredQuantity == null || enteredUnit == null || enteredQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari nol dan satuan wajib dipilih.");
        }
        if (baseUnit == null || baseUnit.isBlank() || conversionUnit == null || conversionUnit.isBlank()
                || conversionFactor == null || conversionFactor.signum() <= 0) {
            throw new IllegalArgumentException("Data satuan barang belum lengkap.");
        }
        BigDecimal baseQuantity;
        if (sameUnit(enteredUnit, baseUnit)) {
            baseQuantity = enteredQuantity;
        } else if (sameUnit(enteredUnit, conversionUnit)) {
            baseQuantity = enteredQuantity.multiply(conversionFactor);
        } else {
            throw incompatibleUnitException();
        }
        try {
            return baseQuantity.setScale(3, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Hasil konversi melebihi ketelitian 3 angka desimal.", exception);
        }
    }

    public static BigDecimal toBaseQuantityAllowZero(BigDecimal enteredQuantity, String enteredUnit, String baseUnit) {
        if (enteredQuantity == null || enteredUnit == null || enteredQuantity.signum() < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif dan satuan wajib dipilih.");
        }
        if (enteredQuantity.signum() == 0) {
            toBaseQuantity(BigDecimal.ONE, enteredUnit, baseUnit);
            return BigDecimal.ZERO.setScale(3);
        }
        return toBaseQuantity(enteredQuantity, enteredUnit, baseUnit);
    }

    public static BigDecimal toBaseQuantityAllowZero(BigDecimal enteredQuantity, String enteredUnit, String baseUnit,
                                                     String conversionUnit, BigDecimal conversionFactor) {
        if (enteredQuantity == null || enteredUnit == null || enteredQuantity.signum() < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif dan satuan wajib dipilih.");
        }
        if (enteredQuantity.signum() == 0) {
            toBaseQuantity(BigDecimal.ONE, enteredUnit, baseUnit, conversionUnit, conversionFactor);
            return BigDecimal.ZERO.setScale(3);
        }
        return toBaseQuantity(enteredQuantity, enteredUnit, baseUnit, conversionUnit, conversionFactor);
    }

    private static boolean sameUnit(String first, String second) {
        return canonicalBaseUnit(first).equalsIgnoreCase(canonicalBaseUnit(second));
    }

    private static BigDecimal incompatibleUnit() {
        throw incompatibleUnitException();
    }

    private static IllegalArgumentException incompatibleUnitException() {
        return new IllegalArgumentException("Satuan input tidak sesuai dengan satuan dasar barang.");
    }

    private static String normalize(String unit) {
        return unit.trim().toLowerCase(Locale.ROOT);
    }
}
