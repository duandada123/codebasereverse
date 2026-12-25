package com.sgcc.ywzt.invoice.infrastructure.utils;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.Locale;
import javax.persistence.OptimisticLockException;

public final class JpaWriteConflictUtils {
    private JpaWriteConflictUtils() {
    }

    public static boolean matches(Throwable failure, String... constraints) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof OptimisticLockingFailureException || cause instanceof OptimisticLockException) {
                return true;
            }
            if (cause instanceof ConstraintViolationException) {
                String constraint = ((ConstraintViolationException) cause).getConstraintName();
                if (constraint != null) {
                    String name = constraint.toLowerCase(Locale.ROOT);
                    for (String expected : constraints) {
                        if (name.contains(expected)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
