package com.example.url_shortener.service;

import com.example.url_shortener.dto.UrlStatsResponse;
import com.example.url_shortener.entity.Url;
import com.example.url_shortener.exception.UrlExpiredException;
import com.example.url_shortener.exception.UrlNotFoundException;
import com.example.url_shortener.repository.UrlRepository;
import org.springframework.stereotype.Service;
import com.example.url_shortener.exception.UrlNotFoundException;
import org.springframework.cache.annotation.Cacheable;


import java.net.URL;
import java.time.LocalDateTime;
import java.util.UUID;


@Service
public class UrlService {
    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    private String generateShortCode() {
        String shortCode;
        do {
            shortCode = UUID.randomUUID().toString().substring(0, 8);
        }
        while (urlRepository.existsByShortCode(shortCode));
        return shortCode;
    }
    public Url createShortUrl(String originalUrl,Long expiryHours){
        String shortCode = generateShortCode();
        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());
        if(expiryHours != null){
            url.setExpiresAt(LocalDateTime.now().plusHours(expiryHours));
        }
        url.setClickCount(0L);
        return urlRepository.save(url);
    }

    public Url getByShortCode(String shortCode){
        Url url =  getCachedUrl(shortCode);
        url.setClickCount(url.getClickCount()+1);
        if(url.getExpiresAt() != null && LocalDateTime.now().isAfter(url.getExpiresAt())){
            throw new UrlExpiredException("Short URL has expired");
        }
        return urlRepository.save(url);
    }

    public UrlStatsResponse getUrlStats(String shortCode){
        Url url = urlRepository.findByShortCode(shortCode).orElseThrow(() -> new UrlNotFoundException("Short URL Not Found"));
        return new UrlStatsResponse(url.getOriginalUrl(),url.getShortCode(),url.getClickCount(),url.getCreatedAt(),url.getExpiresAt());
    }
    @Cacheable(value = "urls",key="#shortCode")
    public Url getCachedUrl(String shortCode){
        return urlRepository.findByShortCode(shortCode).orElseThrow(() -> new UrlNotFoundException("Short URL Not Found"));
    }
}
