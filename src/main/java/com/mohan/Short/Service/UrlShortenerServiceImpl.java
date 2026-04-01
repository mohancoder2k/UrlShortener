package com.mohan.Short.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mohan.Short.Entity.ShortUrl;
import com.mohan.Short.Repository.ShortUrlRepository;
import com.mohan.Short.Util.ShortCodeGenerator;

import java.util.Optional;

@Service
@Transactional
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private final ShortUrlRepository shortUrlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private static final int MAX_COLLISION_RETRIES = 10;

    public UrlShortenerServiceImpl(ShortUrlRepository shortUrlRepository, 
                                  ShortCodeGenerator shortCodeGenerator) {
        this.shortUrlRepository = shortUrlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
    }

    @Override
    public ShortUrl createShortUrl(String originalUrl) {
        return shortUrlRepository.findByOriginalUrl(originalUrl)
                .orElseGet(() -> createAndSaveNewUrl(originalUrl));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> getOriginalUrl(String shortCode) {
        return shortUrlRepository.findByShortCode(shortCode)
                .map(ShortUrl::getOriginalUrl);
    }

    private ShortUrl createAndSaveNewUrl(String originalUrl) {
        String shortCode = generateUniqueShortCode();
        
        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(shortCode);

        return shortUrlRepository.save(shortUrl);
    }

    private String generateUniqueShortCode() {
        int attempts = 0;
        while (attempts < MAX_COLLISION_RETRIES) {
            String shortCode = shortCodeGenerator.generate();
            if (shortUrlRepository.findByShortCode(shortCode).isEmpty()) {
                return shortCode;
            }
            attempts++;
        }
        throw new RuntimeException("Failed to generate unique short code after " + 
                MAX_COLLISION_RETRIES + " attempts");
    }
}
