package com.example.mandate.dto;

import java.util.List;

public class MandateResponse {
    private final String status;
    private final List<String> imageNames;

    public MandateResponse(String status, List<String> imageNames) {
        this.status = status;
        this.imageNames = List.copyOf(imageNames);
    }

    public String getStatus() {
        return status;
    }

    public List<String> getImageNames() {
        return imageNames;
    }
}
