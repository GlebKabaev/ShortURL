package a.home.shorturl.service;

import a.home.shorturl.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlShortenerTest {

    @Mock
    private UrlRepository urlRepository;

    private UrlShortener urlShortener;

    @BeforeEach
    void setUp() {
        urlShortener = new UrlShortener(urlRepository);
    }

    @Test
    void generateUniqueUrl_ShouldReturn5CharString() {
        when(urlRepository.existsUrlByShortUrl(anyString())).thenReturn(false);

        String result = urlShortener.generateUniqueUrl();

        assertNotNull(result);
        assertEquals(5, result.length());
        verify(urlRepository, times(1)).existsUrlByShortUrl(result);
    }

    @Test
    void generateUniqueUrl_ShouldRetry_WhenUrlExists() {
        when(urlRepository.existsUrlByShortUrl(anyString()))
                .thenReturn(true)
                .thenReturn(false);

        String result = urlShortener.generateUniqueUrl();

        assertNotNull(result);
        assertEquals(5, result.length());

        verify(urlRepository, times(2)).existsUrlByShortUrl(anyString());
    }
}