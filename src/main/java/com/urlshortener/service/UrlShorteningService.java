package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.entity.AppUser;
import com.urlshortener.entity.UrlMapping;
import com.urlshortener.exception.AliasAlreadyExistsException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.AppUserRepository;
import com.urlshortener.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UrlShorteningService {

    private final UrlMappingRepository urlMappingRepository;
    private final AppUserRepository userRepository;
    private final Base62Encoder base62Encoder;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public UrlShorteningService(UrlMappingRepository urlMappingRepository, 
                                AppUserRepository userRepository, 
                                Base62Encoder base62Encoder) {
        this.urlMappingRepository = urlMappingRepository;
        this.userRepository = userRepository;
        this.base62Encoder = base62Encoder;
    }

    @Transactional
    public UrlResponse shortenUrl(CreateUrlRequest request, String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        LocalDateTime expiresAt = null;
        if (request.getExpiresInDays() != null) {
            expiresAt = LocalDateTime.now().plusDays(request.getExpiresInDays());
        }

        UrlMapping mapping;

        if (request.getCustomAlias() != null && !request.getCustomAlias().isBlank()) {
            String alias = request.getCustomAlias().trim();
            if (urlMappingRepository.existsByShortCode(alias)) {
                throw new AliasAlreadyExistsException("Alias '" + alias + "' is already taken");
            }
            mapping = UrlMapping.builder()
                    .originalUrl(request.getOriginalUrl())
                    .shortCode(alias)
                    .customAlias(true)
                    .appUser(user)
                    .expiresAt(expiresAt)
                    .build();
            mapping = urlMappingRepository.save(mapping);
        } else {
            // Save temporary record to obtain sequential database ID for Base62 encoding
            mapping = UrlMapping.builder()
                    .originalUrl(request.getOriginalUrl())
                    .shortCode("")
                    .customAlias(false)
                    .appUser(user)
                    .expiresAt(expiresAt)
                    .build();
            mapping = urlMappingRepository.save(mapping);

            String encodedCode = base62Encoder.encode(mapping.getId());
            mapping.setShortCode(encodedCode);
            mapping = urlMappingRepository.save(mapping);
        }

        return mapToResponse(mapping);
    }

    @Transactional
    public String resolveUrl(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL code '" + shortCode + "' not found"));

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlNotFoundException("Short URL code '" + shortCode + "' has expired");
        }

        // Increment click count atomically via JPA update
        urlMappingRepository.incrementClickCount(mapping.getId(), LocalDateTime.now());

        return mapping.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public List<UrlResponse> getUrlsByUser(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return urlMappingRepository.findByAppUserOrderByCreatedAtDesc(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlInfo(String shortCode, String username) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL mapping not found for code: " + shortCode));

        if (!mapping.getAppUser().getUsername().equals(username)) {
            throw new SecurityException("Unauthorized access to this URL mapping");
        }

        return mapToResponse(mapping);
    }

    @Transactional
    public void deleteUrl(String shortCode, String username) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL mapping not found for code: " + shortCode));

        if (!mapping.getAppUser().getUsername().equals(username)) {
            throw new SecurityException("Unauthorized action on this URL mapping");
        }

        urlMappingRepository.delete(mapping);
    }

    @Transactional
    public void cleanupExpiredUrls() {
        urlMappingRepository.deleteExpiredUrls(LocalDateTime.now());
    }

    private UrlResponse mapToResponse(UrlMapping mapping) {
        return UrlResponse.builder()
                .shortCode(mapping.getShortCode())
                .shortUrl(baseUrl + "/" + mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .clickCount(mapping.getClickCount())
                .lastAccessedAt(mapping.getLastAccessedAt())
                .createdAt(mapping.getCreatedAt())
                .expiresAt(mapping.getExpiresAt())
                .build();
    }
}
