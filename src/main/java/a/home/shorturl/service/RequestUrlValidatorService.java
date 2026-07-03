package a.home.shorturl.service;

import a.home.shorturl.entity.Url;
import a.home.shorturl.exception.UrlNotValidException;
import a.home.shorturl.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RequestUrlValidatorService {
    private final UrlRepository urlRepository;

    public void validateExistByShortName(String shortname) {
        if (!urlRepository.existsUrlByShortUrl(shortname)) {
            throw new UrlNotValidException("Url is not exist");
        }
    }

    public void validateExpDate(Url url) {
        if (url.getExpireDate().isBefore(LocalDate.now())) {
            throw new UrlNotValidException("Short Url is expired");
        }
    }
}
