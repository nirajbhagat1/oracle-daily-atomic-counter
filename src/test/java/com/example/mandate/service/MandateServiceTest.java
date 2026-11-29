package com.example.mandate.service;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MandateServiceTest {
    @Test void formatsRange() {
        assertEquals(List.of("IMG_2026001_000000101.jpg","IMG_2026001_000000102.jpg","IMG_2026001_000000103.jpg"),
            MandateService.formatNames(LocalDate.of(2026,1,1),3,103));
    }
    @Test void separatesYears() {
        assertNotEquals(MandateService.formatNames(LocalDate.of(2026,1,1),2,2),
            MandateService.formatNames(LocalDate.of(2027,1,1),2,2));
    }
}
