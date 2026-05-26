package com.urlshortener.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public class CreateUrlRequest {

    @NotBlank(message = "Original URL cannot be blank")
    @URL(message = "Invalid URL format")
    @Size(max = 2048, message = "URL is too long")
    private String originalUrl;

    @Pattern(regexp = "^[a-zA-Z0-9_-]*$", message = "Custom alias can only contain alphanumeric characters, hyphens or underscores")
    @Size(max = 50, message = "Custom alias must not exceed 50 characters")
    private String customAlias;

    @Min(value = 1, message = "Expiry duration must be at least 1 day")
    private Integer expiresInDays;

    public CreateUrlRequest() {
    }

    public CreateUrlRequest(String originalUrl, String customAlias, Integer expiresInDays) {
        this.originalUrl = originalUrl;
        this.customAlias = customAlias;
        this.expiresInDays = expiresInDays;
    }

    // Getters and Setters
    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(String customAlias) {
        this.customAlias = customAlias;
    }

    public Integer getExpiresInDays() {
        return expiresInDays;
    }

    public void setExpiresInDays(Integer expiresInDays) {
        this.expiresInDays = expiresInDays;
    }
}
