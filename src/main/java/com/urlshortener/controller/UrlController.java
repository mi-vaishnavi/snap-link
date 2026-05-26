package com.urlshortener.controller;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.service.UrlShorteningService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/urls")
public class UrlController {

    private final UrlShorteningService urlShorteningService;

    public UrlController(UrlShorteningService urlShorteningService) {
        this.urlShorteningService = urlShorteningService;
    }

    @PostMapping
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        UrlResponse response = urlShorteningService.shortenUrl(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UrlResponse>> getUserUrls(@AuthenticationPrincipal UserDetails userDetails) {
        List<UrlResponse> urls = urlShorteningService.getUrlsByUser(userDetails.getUsername());
        return ResponseEntity.ok(urls);
    }

    @GetMapping("/{code}")
    public ResponseEntity<UrlResponse> getUrlInfo(
            @PathVariable("code") String code,
            @AuthenticationPrincipal UserDetails userDetails) {
        UrlResponse response = urlShorteningService.getUrlInfo(code, userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteUrl(
            @PathVariable("code") String code,
            @AuthenticationPrincipal UserDetails userDetails) {
        urlShorteningService.deleteUrl(code, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
