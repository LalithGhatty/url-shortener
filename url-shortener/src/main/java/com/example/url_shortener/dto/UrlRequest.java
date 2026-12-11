package com.example.url_shortener.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public class UrlRequest {
    @NotBlank(message = "URL cannot be empty")
    @URL(message ="Please enter a valid URL")
    private String originalUrl;

    private Long expiryInHours;

    public String getOriginalUrl(){
        return originalUrl;
    }
    public void setOriginalUrl(String originalUrl){
        this.originalUrl = originalUrl;
    }

    public Long getExpiryInHours(){
        return expiryInHours;
    }
    public void setExpiryInHours(Long expiryInHours){
        this.expiryInHours = expiryInHours;
    }
}
