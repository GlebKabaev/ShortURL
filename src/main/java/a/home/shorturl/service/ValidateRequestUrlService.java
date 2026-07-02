package a.home.shorturl.service;

import a.home.shorturl.entity.Url;
import a.home.shorturl.exception.UrlNotValidException;
import a.home.shorturl.repository.UrlRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

import java.time.LocalDate;

@Service
public class ValidateRequestUrlService extends UrlValidate {
    public ValidateRequestUrlService(UrlRepository urlRepository) {
        super(urlRepository);
    }

    @Override
    public void validateExistByShortName(String shortname) {
        if (!this.urlRepository.existsUrlByShortUrl(shortname)) {
            throw new UrlNotValidException("Url is not exist");
        }
    }

    public void validateExpDate(Url url) {
        if (url.getExpireDate().isBefore(LocalDate.now())) {
            throw new UrlNotValidException("Short Url is expired");
        }
    }
}
