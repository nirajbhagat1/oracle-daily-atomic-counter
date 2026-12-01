package com.example.mandate.entity;

import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "IMAGE_DAILY_COUNTER")
public class ImageDailyCounter {
    @Id
    @Column(name = "COUNTER_DATE", nullable = false)
    private LocalDate counterDate;

    @Column(name = "LAST_COUNTER", nullable = false)
    private Long lastCounter;

    protected ImageDailyCounter() { }

    public LocalDate getCounterDate() { return counterDate; }
    public Long getLastCounter() { return lastCounter; }
}
