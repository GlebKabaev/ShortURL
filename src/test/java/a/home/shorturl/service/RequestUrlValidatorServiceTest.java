package a.home.shorturl.service;

import a.home.shorturl.entity.Url;
import a.home.shorturl.exception.UrlNotValidException;
import a.home.shorturl.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestUrlValidatorServiceTest {

    @Mock
    private UrlRepository urlRepository;

    private RequestUrlValidatorService validatorService;

    @BeforeEach
    void setUp() {
        validatorService = new RequestUrlValidatorService(urlRepository);
    }

    @Test
    void validateExistByShortName_ShouldThrowException_WhenUrlDoesNotExist() {
        String shortUrl = "notfound";
        when(urlRepository.existsUrlByShortUrl(shortUrl)).thenReturn(false);

        UrlNotValidException exception = assertThrows(
                UrlNotValidException.class,
                () -> validatorService.validateExistByShortName(shortUrl)
        );
        assertEquals("Url is not exist", exception.getMessage());
    }

    @Test
    void validateExpDate_ShouldThrowException_WhenDateIsBeforeNow() {
        Url expiredUrl = new Url();
        expiredUrl.setExpireDate(LocalDate.now().minusDays(1));

        UrlNotValidException exception = assertThrows(
                UrlNotValidException.class,
                () -> validatorService.validateExpDate(expiredUrl)
        );
        assertEquals("Short Url is expired", exception.getMessage());
    }

    @Test
    void validateExpDate_ShouldNotThrowException_WhenDateIsFutureOrToday() {
        Url validUrl = new Url();
        validUrl.setExpireDate(LocalDate.now().plusDays(1));

        Url todayUrl = new Url();
        todayUrl.setExpireDate(LocalDate.now());

        assertDoesNotThrow(() -> validatorService.validateExpDate(validUrl));
        assertDoesNotThrow(() -> validatorService.validateExpDate(todayUrl));
    }
}