package com.example.mandate.service;
import java.sql.Date;
import java.sql.Types;
import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
@Service
public class ImageCounterService {
    private final JdbcTemplate jdbc;
    public ImageCounterService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public long allocateCounter(LocalDate date, int count) {
        if (date == null || count < 2 || count > 3) throw new IllegalArgumentException("Date and 2–3 images required");
        return jdbc.execute("{call ALLOCATE_IMAGE_COUNTER(?, ?, ?)}",
            (CallableStatementCallback<Long>) cs -> {
                cs.setDate(1, Date.valueOf(date));
                cs.setInt(2, count);
                cs.registerOutParameter(3, Types.NUMERIC);
                cs.execute();
                long last = cs.getLong(3);
                if (cs.wasNull() || last < count) throw new IllegalStateException("Invalid allocated counter");
                return last;
            });
    }
}
