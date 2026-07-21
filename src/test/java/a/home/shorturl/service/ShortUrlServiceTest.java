package a.home.shorturl.service;

import a.home.shorturl.dto.UrlCreateRequestDto;
import a.home.shorturl.entity.Url;
import a.home.shorturl.mapper.UrlMapper;
import a.home.shorturl.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    @Mock
    private NewUrlValidatorService newUrlValidatorService;
    @Mock
    private RequestUrlValidatorService requestUrlValidatorService;
    @Mock
    private UrlMapper urlMapper;
    @Mock
    private UrlRepository urlRepository;
    @Mock
    private UrlShortener urlShortener;

    private ShortUrlService shortUrlService;

    private final String domain = "test-domain.com";

    @BeforeEach
    void setUp() {
        shortUrlService = new ShortUrlService(
                newUrlValidatorService,
                requestUrlValidatorService,
                urlMapper,
                urlRepository,
                domain,
                urlShortener
        );
    }

    @Test
    void createUrl_ShouldSaveUrlAndReturnFormattedString_WhenShortUrlProvided() {
        UrlCreateRequestDto dto = new UrlCreateRequestDto();
        dto.setFullUrl("https://google.com");
        dto.setShortUrl("googl");

        Url mappedUrl = new Url();
        mappedUrl.setFullUrl(dto.getFullUrl());
        mappedUrl.setShortUrl(dto.getShortUrl());

        doNothing().when(newUrlValidatorService).validateUrlDomain(dto.getFullUrl());
        doNothing().when(newUrlValidatorService).validateExistByShortName(dto.getShortUrl());
        when(urlMapper.dtoToEntity(dto)).thenReturn(mappedUrl);

        String result = shortUrlService.createUrl(dto);

        assertEquals("http://test-domain.com/googl", result);

        ArgumentCaptor<Url> urlCaptor = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository).save(urlCaptor.capture());

        Url savedUrl = urlCaptor.getValue();
        assertNotNull(savedUrl.getExpireDate());
        assertEquals(LocalDate.now().plusMonths(1), savedUrl.getExpireDate());
    }

    @Test
    void createUrl_ShouldGenerateShortUrl_WhenShortUrlNotProvided() {
        UrlCreateRequestDto dto = new UrlCreateRequestDto();
        dto.setFullUrl("https://google.com");

        Url mappedUrl = new Url();
        mappedUrl.setFullUrl(dto.getFullUrl());

        doNothing().when(newUrlValidatorService).validateUrlDomain(dto.getFullUrl());
        when(urlMapper.dtoToEntity(dto)).thenReturn(mappedUrl);
        when(urlShortener.generateUniqueUrl()).thenReturn("abcde");

        String result = shortUrlService.createUrl(dto);

        assertEquals("http://test-domain.com/abcde", result);

        ArgumentCaptor<Url> urlCaptor = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository).save(urlCaptor.capture());

        Url savedUrl = urlCaptor.getValue();
        assertEquals("abcde", savedUrl.getShortUrl());
        assertEquals(LocalDate.now().plusMonths(1), savedUrl.getExpireDate());
    }

    @Test
    void createUrl_ShouldSetCustomExpiration_WhenExpiresInMonthsProvided() {
        UrlCreateRequestDto dto = new UrlCreateRequestDto();
        dto.setFullUrl("https://google.com");
        dto.setExpiresInMonths(6);

        Url mappedUrl = new Url();
        mappedUrl.setFullUrl(dto.getFullUrl());

        doNothing().when(newUrlValidatorService).validateUrlDomain(dto.getFullUrl());
        when(urlMapper.dtoToEntity(dto)).thenReturn(mappedUrl);
        when(urlShortener.generateUniqueUrl()).thenReturn("abcde");

        shortUrlService.createUrl(dto);

        ArgumentCaptor<Url> urlCaptor = ArgumentCaptor.forClass(Url.class);
        verify(urlRepository).save(urlCaptor.capture());

        Url savedUrl = urlCaptor.getValue();
        assertEquals(LocalDate.now().plusMonths(6), savedUrl.getExpireDate());
    }

    @Test
    void redirect_ShouldReturnFullUrl_WhenValidShortUrlProvided() {
        String shortUrl = "googl";
        Url urlEntity = new Url();
        urlEntity.setFullUrl("https://google.com");

        doNothing().when(requestUrlValidatorService).validateExistByShortName(shortUrl);
        when(urlRepository.findByShortUrl(shortUrl)).thenReturn(urlEntity);
        doNothing().when(requestUrlValidatorService).validateExpDate(urlEntity);

        String result = shortUrlService.redirect(shortUrl);

        assertEquals("https://google.com", result);

        verify(requestUrlValidatorService).validateExistByShortName(shortUrl);
        verify(urlRepository).findByShortUrl(shortUrl);
        verify(requestUrlValidatorService).validateExpDate(urlEntity);
    }
}