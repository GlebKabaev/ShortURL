package a.home.shorturl.service;

import a.home.shorturl.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class UrlShortener {

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int LENGTH = 5;

    private final SecureRandom random = new SecureRandom();
    private final UrlRepository urlRepository;

    public String generateUniqueUrl() {
        String shortUrl;
        do {
            shortUrl = generateRandomString();
        } while (urlRepository.existsUrlByShortUrl(shortUrl));

        return shortUrl;
    }
    private String generateRandomString() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
