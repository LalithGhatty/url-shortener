package com.example.url_shortener.service;

import com.example.url_shortener.entity.Url;
import com.example.url_shortener.exception.UrlNotFoundException;
import com.example.url_shortener.repository.UrlRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CachedUrlService {

    private final UrlRepository urlRepository;

    public CachedUrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Cacheable(value = "urls", key = "#shortCode")
    public  Url getCachedUrl(String shortCode) {
        System.out.println("Fetching URL from MySQL: " + shortCode);

        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException("Short URL Not Found"));
    }
}