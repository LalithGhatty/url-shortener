package com.example.url_shortener.service;

import com.example.url_shortener.dto.UrlStatsResponse;
import com.example.url_shortener.entity.Url;
import com.example.url_shortener.exception.UrlExpiredException;

import com.example.url_shortener.repository.UrlRepository;
import org.springframework.stereotype.Service;
import com.example.url_shortener.exception.UrlNotFoundException;

import com.example.url_shortener.service.CachedUrlService;
import org.springframework.cache.annotation.CachePut;
import org.springframework.transaction.annotation.Transactional;



import java.net.URL;
import java.time.LocalDateTime;
import java.util.UUID;


@Service
public class UrlService {
    private final UrlRepository urlRepository;
    private final CachedUrlService cachedUrlService;

    public UrlService(UrlRepository urlRepository,CachedUrlService cachedUrlService) {
        this.urlRepository = urlRepository;
        this.cachedUrlService = cachedUrlService;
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

    @CachePut(value = "urls", key = "#shortCode")
    @Transactional
    public Url getByShortCode(String shortCode) {

        Url url = cachedUrlService.getCachedUrl(shortCode);

        if (url.getExpiresAt() != null &&
                LocalDateTime.now().isAfter(url.getExpiresAt())) {
            throw new UrlExpiredException("Short URL has expired");
        }

        urlRepository.incrementClickCount(url.getId());

        return urlRepository.findById(url.getId())
                .orElseThrow(() ->
                        new UrlNotFoundException("Short URL Not Found"));
    }
    public UrlStatsResponse getUrlStats(String shortCode){
        Url url = urlRepository.findByShortCode(shortCode).orElseThrow(() -> new UrlNotFoundException("Short URL Not Found"));
        return new UrlStatsResponse(url.getOriginalUrl(),url.getShortCode(),url.getClickCount(),url.getCreatedAt(),url.getExpiresAt());
    }
}
