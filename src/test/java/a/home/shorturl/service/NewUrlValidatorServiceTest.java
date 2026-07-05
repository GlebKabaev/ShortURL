package a.home.shorturl.service;

import a.home.shorturl.exception.UrlNotValidException;
import a.home.shorturl.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewUrlValidatorServiceTest {

    @Mock
    private UrlRepository urlRepository;

    private NewUrlValidatorService validatorService;

    private final String myDomain = "my-short.com";

    @BeforeEach
    void setUp() {
        validatorService = new NewUrlValidatorService(myDomain, urlRepository);
    }

    @Test
    void validateExistByShortName_ShouldThrowException_WhenNameExists() {
        String shortUrl = "existing";
        when(urlRepository.existsUrlByShortUrl(shortUrl)).thenReturn(true);

        UrlNotValidException exception = assertThrows(
                UrlNotValidException.class,
                () -> validatorService.validateExistByShortName(shortUrl)
        );
        assertEquals("short url name already exist", exception.getMessage());
    }

    @Test
    void validateExistByShortName_ShouldNotThrowException_WhenNameIsUnique() {
        String shortUrl = "unique";
        when(urlRepository.existsUrlByShortUrl(shortUrl)).thenReturn(false);

        assertDoesNotThrow(() -> validatorService.validateExistByShortName(shortUrl));
    }

    @Test
    void validateUrlDomain_ShouldThrowException_WhenDomainIsSameAsServiceDomain() {
        String url1 = "http://my-short.com/somepath";
        String url2 = "https://www.my-short.com/otherpath";

        assertThrows(UrlNotValidException.class, () -> validatorService.validateUrlDomain(url1));
        assertThrows(UrlNotValidException.class, () -> validatorService.validateUrlDomain(url2));
    }

    @Test
    void validateUrlDomain_ShouldNotThrowException_WhenDomainIsDifferent() {
        String externalUrl = "https://habr.com/ru/articles/";

        assertDoesNotThrow(() -> validatorService.validateUrlDomain(externalUrl));
    }

    @Test
    void validateUrlDomain_ShouldThrowException_WhenUrlIsMalformed() {
        String malformedUrl = "not-a-valid-url:^^^";

        assertThrows(UrlNotValidException.class, () -> validatorService.validateUrlDomain(malformedUrl));
    }
}