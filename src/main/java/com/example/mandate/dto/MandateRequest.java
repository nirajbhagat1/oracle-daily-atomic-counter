package com.example.mandate.dto;

public class MandateRequest {
    private int imageCount;

    public MandateRequest() {}

    public MandateRequest(int imageCount) {
        this.imageCount = imageCount;
    }

    public int getImageCount() {
        return imageCount;
    }

    public void setImageCount(int imageCount) {
        this.imageCount = imageCount;
    }
}
