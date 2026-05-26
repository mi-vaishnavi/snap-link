package com.urlshortener.config;

import com.urlshortener.service.UrlShorteningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpirationScheduler.class);
    
    private final UrlShorteningService urlShorteningService;

    public ExpirationScheduler(UrlShorteningService urlShorteningService) {
        this.urlShorteningService = urlShorteningService;
    }

    // Run every hour to clean up expired short URL entries
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupExpiredUrls() {
        log.info("Starting scheduled cleanup of expired URLs...");
        urlShorteningService.cleanupExpiredUrls();
        log.info("Expired URLs cleanup task completed.");
    }
}
