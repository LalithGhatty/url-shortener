package com.example.url_shortener.controller;

import com.example.url_shortener.dto.UrlRequest;
import com.example.url_shortener.dto.UrlResponse;
import com.example.url_shortener.entity.Url;
import com.example.url_shortener.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.url_shortener.dto.UrlStatsResponse;

import java.net.URI;


@RestController
@RequestMapping("/api/urls")
public class UrlController {
   private final UrlService urlService;
   public UrlController(UrlService urlService){
       this.urlService = urlService;
   }
   @PostMapping
    public UrlResponse createShortUrl(@Valid @RequestBody UrlRequest request) {
       Url url = urlService.createShortUrl(request.getOriginalUrl(), request.getExpiryInHours());
       String shortUrl = "http://localhost:8080/api/urls/" + url.getShortCode();
       return new UrlResponse(url.getOriginalUrl(), url.getShortCode(), shortUrl);
   }
   @GetMapping("/{shortCode}")
    public ResponseEntity<Object> redirect(@PathVariable String shortCode){
       Url url = urlService.getByShortCode(shortCode);
       return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url.getOriginalUrl())).build();
   }
   @GetMapping("/{shortCode}/stats")
    public UrlStatsResponse getUrlStats(@PathVariable String shortCode){
       return urlService.getUrlStats(shortCode);
   }
}
