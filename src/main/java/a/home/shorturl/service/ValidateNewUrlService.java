package a.home.shorturl.service;

import a.home.shorturl.exception.UrlNotValidException;
import a.home.shorturl.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;

@Service
public class ValidateNewUrlService extends UrlValidate {
    private static final String MY_DOMAIN = "localhost:8080";
    public ValidateNewUrlService(UrlRepository urlRepository) {
        super(urlRepository);
    }


    public void validateExistByShortName(String shortUrl) {
        if (this.urlRepository.existsUrlByShortUrl(shortUrl)) {
            throw new UrlNotValidException("short url name already exist");
        }
    }

    public void validateUrlDomain(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host.equalsIgnoreCase(MY_DOMAIN) || host.equalsIgnoreCase("www." + MY_DOMAIN)) {
                throw new UrlNotValidException("Url domain is not available");
            }

        } catch (URISyntaxException e) {
            throw new UrlNotValidException(e.getMessage());
        }
    }

}
