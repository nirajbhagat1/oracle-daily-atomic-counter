package com.example.mandate.repository;

import com.example.mandate.entity.ImageDailyCounter;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ImageCounterRepository extends JpaRepository<ImageDailyCounter, LocalDate> {

    // Atomic arithmetic update: Oracle locks today's row until transaction commit.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE IMAGE_DAILY_COUNTER " +
            "SET LAST_COUNTER = LAST_COUNTER + :count " +
            "WHERE COUNTER_DATE = :counterDate " +
            "AND LAST_COUNTER <= 999999999 - :count",
            nativeQuery = true)
    int increment(@Param("counterDate") LocalDate counterDate,
                  @Param("count") int count);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "INSERT INTO IMAGE_DAILY_COUNTER " +
            "(COUNTER_DATE, LAST_COUNTER) VALUES (:counterDate, :count)",
            nativeQuery = true)
    int insertInitial(@Param("counterDate") LocalDate counterDate,
                      @Param("count") int count);

    @Query(value = "SELECT LAST_COUNTER FROM IMAGE_DAILY_COUNTER " +
            "WHERE COUNTER_DATE = :counterDate", nativeQuery = true)
    Long currentValue(@Param("counterDate") LocalDate counterDate);
}
