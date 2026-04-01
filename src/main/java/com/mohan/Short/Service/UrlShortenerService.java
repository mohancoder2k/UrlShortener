package com.mohan.Short.Service;


import java.util.Optional;

import com.mohan.Short.Entity.ShortUrl;

public interface UrlShortenerService {
    
    /**
     * Creates a short URL for the given original URL.
     */
    ShortUrl createShortUrl(String originalUrl);

    /**
     * Retrieves the original URL for a given short code.
     */
    Optional<String> getOriginalUrl(String shortCode);
}