package a.home.shorturl.service;

import a.home.shorturl.dto.UrlCreateRequestDto;
import a.home.shorturl.entity.Url;
import a.home.shorturl.mapper.UrlMapper;
import a.home.shorturl.repository.UrlRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ShortUrlService {

    private static final int EXPIRATION_MONTHS = 1;
    private static final String URL_FORMAT = "https://%s/%s";

    private final NewUrlValidatorService newUrlValidatorService;
    private final RequestUrlValidatorService requestUrlValidatorService;
    private final UrlMapper urlMapper;
    private final UrlRepository urlRepository;
    private final String domain;

    public ShortUrlService(
            NewUrlValidatorService urlValidatorService, RequestUrlValidatorService requestUrlValidatorService,
            UrlMapper urlMapper,
            UrlRepository urlRepository,
            @Value("${domain}") String domain) {

        this.newUrlValidatorService = urlValidatorService;
        this.requestUrlValidatorService = requestUrlValidatorService;
        this.urlMapper = urlMapper;
        this.urlRepository = urlRepository;
        this.domain = domain;
    }

    @Transactional
    public String createUrl(UrlCreateRequestDto urlDto) {
        newUrlValidatorService.validateUrlDomain(urlDto.getFullUrl());
        newUrlValidatorService.validateExistByShortName(urlDto.getShortUrl());

        Url url = urlMapper.dtoToEntity(urlDto);
        url.setExpireDate(LocalDate.now().plusMonths(EXPIRATION_MONTHS));

        urlRepository.save(url);

        return String.format(URL_FORMAT, domain, url.getShortUrl());
    }

    @Transactional
    public String redirect(String shortUrl) {
        requestUrlValidatorService.validateExistByShortName(shortUrl);
        Url url = urlRepository.findByShortUrl(shortUrl);
        requestUrlValidatorService.validateExpDate(url);
        return url.getFullUrl();
    }
}
