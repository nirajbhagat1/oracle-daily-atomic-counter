package com.example.mandate.service;

import java.time.LocalDate;
import java.sql.SQLIntegrityConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/** Repository alternative to the Oracle stored-procedure allocator. */
@Service
public class JpaImageCounterService {
    private final JpaCounterAllocationTx transaction;

    public JpaImageCounterService(JpaCounterAllocationTx transaction) {
        this.transaction = transaction;
    }

    public long allocateCounter(LocalDate date, int count) {
        if (date == null || (count != 2 && count != 3)) {
            throw new IllegalArgumentException("Date and 2–3 images required");
        }
        try {
            return transaction.allocateOnce(date, count);
        } catch (DataIntegrityViolationException ex) {
            if (!isOracleDuplicateKey(ex)) throw ex;
            // Another instance inserted today's row first.
            // Previous transaction has rolled back; this call starts a fresh one.
            return transaction.allocateOnce(date, count);
        }
    }

    private boolean isOracleDuplicateKey(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof java.sql.SQLException
                    && ((java.sql.SQLException) current).getErrorCode() == 1) {
                return true; // ORA-00001 unique constraint violation
            }
            current = current.getCause();
        }
        return false;
    }
}
