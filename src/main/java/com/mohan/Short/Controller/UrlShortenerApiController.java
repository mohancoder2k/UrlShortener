package com.mohan.Short.Controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.mohan.Short.Entity.ShortUrl;
import com.mohan.Short.Model.ShortenUrlRequest;
import com.mohan.Short.Model.ShortenUrlResponse;
import com.mohan.Short.Service.UrlShortenerService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/urls") // Standard REST versioning
@CrossOrigin(origins = "https://papaya-kangaroo-0cfcac.netlify.app/")
public class UrlShortenerApiController {

    private final UrlShortenerService urlShortenerService;

    public UrlShortenerApiController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    /**
     * API to create a short URL.
     * Expects JSON: { "url": "https://example.com" }
     */
    @PostMapping("/shorten")
    public ResponseEntity<ShortenUrlResponse> shortenUrl(
            @Valid @RequestBody ShortenUrlRequest request, 
            HttpServletRequest httpRequest) {

        ShortUrl shortUrl = urlShortenerService.createShortUrl(request.getUrl());
        
        String baseUrl = getBaseUrl(httpRequest);
        String shortUrlString = baseUrl + "/api/v1/urls/" + shortUrl.getShortCode();
        
        ShortenUrlResponse response = new ShortenUrlResponse();
        // THE NEW FIELD:
        response.setMessage("URL shortened successfully!, : OK"); 
        
        response.setShortCode(shortUrl.getShortCode());
        response.setShortUrl(shortUrlString);
        response.setOriginalUrl(shortUrl.getOriginalUrl());
        response.setCreatedAt(shortUrl.getCreatedAt());
        response.setExpiresAt(shortUrl.getExpiresAt());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * API to resolve a short code. 
     * Any frontend can call this to get the target destination.
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Object> redirectToOriginalUrl(@PathVariable String shortCode) {
        return urlShortenerService.getOriginalUrl(shortCode)
                .map(url -> ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(url))
                        .build())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short code not found"));
    }

    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        
        StringBuilder baseUrl = new StringBuilder();
        baseUrl.append(scheme).append("://").append(serverName);
        
        if ((scheme.equals("http") && serverPort != 80) || 
            (scheme.equals("https") && serverPort != 443)) {
            baseUrl.append(":").append(serverPort);
        }
        
        return baseUrl.toString();
    }
}