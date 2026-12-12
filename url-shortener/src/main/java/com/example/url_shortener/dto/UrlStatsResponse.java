package com.example.url_shortener.dto;

import java.time.LocalDateTime;

public class UrlStatsResponse {
    private String originalUrl;
    private String shortCode;
    private Long totalClicks;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    public UrlStatsResponse(String originalUrl,String shortCode,Long totalClicks,LocalDateTime createdAt,LocalDateTime expiresAt){
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.totalClicks = totalClicks;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public Long getTotalClicks() {
        return totalClicks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

}
