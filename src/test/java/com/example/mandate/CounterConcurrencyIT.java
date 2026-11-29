package com.example.mandate;
import com.example.mandate.service.ImageCounterService;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class CounterConcurrencyIT {
    @Autowired ImageCounterService counters;
    @Test void concurrentRangesNeverOverlap() throws Exception {
        LocalDate date = LocalDate.now();
        ExecutorService pool = Executors.newFixedThreadPool(12);
        try {
            List<Future<Long>> results = new ArrayList<>();
            for (int i=0;i<100;i++) results.add(pool.submit(() -> counters.allocateCounter(date,3)));
            Set<Long> seen = new HashSet<>();
            for (Future<Long> result: results) {
                long last = result.get(30, TimeUnit.SECONDS);
                for(long n=last-2;n<=last;n++) assertTrue(seen.add(n), "Duplicate counter: "+n);
            }
            assertEquals(300,seen.size());
        } finally { pool.shutdownNow(); }
    }
}
