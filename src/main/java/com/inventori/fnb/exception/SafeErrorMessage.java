package com.inventori.fnb.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;

import java.sql.SQLException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Set;

public final class SafeErrorMessage {
    private static final String DUPLICATE = "Error, tidak bisa double data";
    private static final String GENERAL = "Error";

    private SafeErrorMessage() {}

    public static String from(Throwable exception) {
        return isDuplicate(exception) ? DUPLICATE : GENERAL;
    }

    private static boolean isDuplicate(Throwable exception) {
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable cause = exception; cause != null && visited.add(cause); cause = cause.getCause()) {
            if (cause instanceof DuplicateKeyException) return true;
            if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                    && violation.getErrorCode() == 1062) return true;
            if (cause instanceof SQLException sql
                    && (sql.getErrorCode() == 1062 || "23505".equals(sql.getSQLState()))) return true;
            String message = cause.getMessage();
            if (message != null) {
                String normalized = message.toLowerCase(Locale.ROOT);
                if (normalized.contains("duplicate entry") || normalized.contains("duplicate key")
                        || normalized.contains("unique constraint") || normalized.contains("unique index")) return true;
            }
        }
        return exception instanceof DataIntegrityViolationException
                && exception.getCause() instanceof DuplicateKeyException;
    }
}