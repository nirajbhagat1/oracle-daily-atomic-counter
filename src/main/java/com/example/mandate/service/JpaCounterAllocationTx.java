package com.example.mandate.service;

import com.example.mandate.repository.ImageCounterRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * One allocation attempt in its own short transaction. Do not perform SFTP IO here.
 * A duplicate-date INSERT rolls this transaction back; the caller retries afresh.
 */
@Service
public class JpaCounterAllocationTx {
    private final ImageCounterRepository repository;

    public JpaCounterAllocationTx(ImageCounterRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public long allocateOnce(LocalDate date, int count) {
        int updated = repository.increment(date, count);
        if (updated == 0) {
            // This also returns zero on daily-counter overflow. Never reset an existing row.
            Long existing = repository.currentValue(date);
            if (existing != null) {
                throw new IllegalStateException("Daily image counter exhausted");
            }
            repository.insertInitial(date, count);
            return count;
        }

        Long last = repository.currentValue(date);
        if (last == null || last < count) {
            throw new IllegalStateException("Counter row unexpectedly missing");
        }
        return last;
    }
}
