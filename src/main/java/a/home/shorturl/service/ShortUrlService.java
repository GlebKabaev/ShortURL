package a.home.shorturl.service;

import a.home.shorturl.dto.UrlCreateRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShortUrlService {
    private final NewUrlValidatorService validateNewUrlService;
    public String createUrl(UrlCreateRequestDto urlDto){
    validateNewUrlService.validateUrlDomain(urlDto.getFullUrl());
    validateNewUrlService.validateExistByShortName(urlDto.getShortUrl());
        // репозиторий -> создать
        // вернуть шорткат
        return "";
    }
}
