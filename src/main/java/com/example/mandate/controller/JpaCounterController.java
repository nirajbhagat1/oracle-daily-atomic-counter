package com.example.mandate.controller;

import com.example.mandate.dto.MandateRequest;
import com.example.mandate.dto.MandateResponse;
import com.example.mandate.service.JpaImageCounterService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Sample endpoint for trying the repository implementation separately
 * from the existing stored-procedure endpoint.
 */
@RestController
@RequestMapping("/api/repository-counter")
public class JpaCounterController {
    private final JpaImageCounterService counters;
    private final ZoneId zone;

    public JpaCounterController(JpaImageCounterService counters,
            @Value("${counter.zone:Asia/Kolkata}") String zone) {
        this.counters = counters;
        this.zone = ZoneId.of(zone);
    }

    @PostMapping("/image-names")
    public MandateResponse allocate(@RequestBody MandateRequest request) {
        if (request == null || request.getImageCount() < 2 || request.getImageCount() > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "2–3 images required");
        }

        LocalDate date = LocalDate.now(zone);
        int count = request.getImageCount();
        long last = counters.allocateCounter(date, count);
        List<String> names = new ArrayList<>();
        for (long n = last - count + 1; n <= last; n++) {
            names.add(String.format(Locale.ROOT, "IMG_%04d%03d_%09d.jpg",
                    date.getYear(), date.getDayOfYear(), n));
        }
        return new MandateResponse("IMAGE_NAMES_ALLOCATED", names);
    }
}
