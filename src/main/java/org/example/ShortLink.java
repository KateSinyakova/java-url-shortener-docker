package org.example;

import java.time.LocalDateTime;
import java.util.UUID;
import java.time.Duration;

public class ShortLink {

    private String originalUrl;
    private String shortCode;
    private UUID ownerId;
    private int clickLimit;
    private int clickCount;
    private LocalDateTime createdAt;
    private final long ttlSeconds;

    public ShortLink(String originalUrl, UUID ownerId, int clickLimit, long ttlSeconds) {
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.clickLimit = clickLimit;
        this.clickCount = 0;
        this.createdAt = LocalDateTime.now();
        this.shortCode = UUID.randomUUID()
                .toString()
                .substring(0, 8);
        this.ttlSeconds = ttlSeconds;
    }


    public ShortLink(
            String originalUrl,
            String shortCode,
            UUID ownerId,
            int clickLimit,
            int clickCount,
            LocalDateTime createdAt,
            long ttlSeconds
    ) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.ownerId = ownerId;
        this.clickLimit = clickLimit;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.ttlSeconds = ttlSeconds;
    }


    public String getShortUrl() {
        return "short.ly/" + shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public int getClickLimit() {
        return clickLimit;
    }

    public int getClickCount() {
        return clickCount;
    }

    public String getShortCode() {
        return shortCode;
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean registerClick() {
        if (clickCount >= clickLimit) {
            return false;
        }

        clickCount++;
        return true;
    }


    public boolean isExpired() {
        LocalDateTime expiresAt =
                createdAt.plusSeconds(ttlSeconds);

        return !LocalDateTime.now().isBefore(expiresAt);
    }


    public void setClickLimit(int newLimit) {
        if (newLimit <= 0 || newLimit < clickCount) {
            throw new IllegalArgumentException(
                    "Новый лимит должен быть положительным " +
                            "и не меньше количества использованных переходов"
            );
        }

        this.clickLimit = newLimit;
    }


}
