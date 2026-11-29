package com.example.mandate.controller;
import com.example.mandate.dto.MandateRequest;
import com.example.mandate.dto.MandateResponse;
import com.example.mandate.service.MandateService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController
@RequestMapping("/api/mandates")
public class MandateController {
    private final MandateService service;
    public MandateController(MandateService service) { this.service = service; }
    @PostMapping("/image-names")
    public MandateResponse allocate(@RequestBody MandateRequest request) {
        if (request == null || request.getImageCount() < 2 || request.getImageCount() > 3)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "2–3 images required");
        return service.generateImageNames(request.getImageCount());
    }
}
