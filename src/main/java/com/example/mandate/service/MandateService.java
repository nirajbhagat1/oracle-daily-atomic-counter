package com.example.mandate.service;
import com.example.mandate.dto.MandateResponse;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class MandateService {
    private final ImageCounterService counters;
    private final ZoneId zone;
    public MandateService(ImageCounterService counters, @Value("${counter.zone:Asia/Kolkata}") String zone) {
        this.counters = counters;
        this.zone = ZoneId.of(zone);
    }
    public MandateResponse generateImageNames(int count) {
        if (count < 2 || count > 3) throw new IllegalArgumentException("2–3 images required");
        LocalDate date = LocalDate.now(zone);
        long last = counters.allocateCounter(date, count);
        return new MandateResponse("IMAGE_NAMES_ALLOCATED", formatNames(date, count, last));
    }
    static List<String> formatNames(LocalDate date, int count, long last) {
        List<String> names = new ArrayList<>();
        long first = last - count + 1;
        for (int i = 0; i < count; i++) {
            names.add(String.format(Locale.ROOT, "IMG_%04d%03d_%09d.jpg", date.getYear(), date.getDayOfYear(), first + i));
        }
        return List.copyOf(names);
    }
}
