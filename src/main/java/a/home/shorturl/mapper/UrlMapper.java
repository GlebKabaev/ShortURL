package a.home.shorturl.mapper;

import a.home.shorturl.dto.UrlCreateRequestDto;
import a.home.shorturl.entity.Url;
import org.springframework.stereotype.Component;

@Component
public class UrlMapper {
    public Url dtoToEntity(UrlCreateRequestDto urlCreateRequestDto) {
        return Url.builder()
                .fullUrl(urlCreateRequestDto.getFullUrl())
                .shortUrl(urlCreateRequestDto.getShortUrl())
                .build();
    }
}
