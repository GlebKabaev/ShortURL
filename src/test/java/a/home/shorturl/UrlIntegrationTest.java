package a.home.shorturl;

import a.home.shorturl.dto.UrlCreateRequestDto;
import a.home.shorturl.entity.Url;
import a.home.shorturl.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "domain=test-domain.com")
@AutoConfigureMockMvc
@Transactional
class UrlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UrlRepository urlRepository;

    @BeforeEach
    void setUp() {
        urlRepository.deleteAll();
    }

    @Test
    void createShortUrl_ShouldSaveToDbAndReturnFormattedString() throws Exception {
        UrlCreateRequestDto requestDto = new UrlCreateRequestDto();
        requestDto.setFullUrl("https://spring.io/projects/spring-boot");
        requestDto.setShortUrl("springboot");

        mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("http://test-domain.com/springboot"));

        assertTrue(urlRepository.existsUrlByShortUrl("springboot"));
        Url savedUrl = urlRepository.findByShortUrl("springboot");
        assertEquals("https://spring.io/projects/spring-boot", savedUrl.getFullUrl());
    }

    @Test
    void createShortUrl_ShouldReturn400_WhenDomainIsSameAsServiceDomain() throws Exception {
        UrlCreateRequestDto requestDto = new UrlCreateRequestDto();
        requestDto.setFullUrl("http://test-domain.com/some-recursive-link");
        requestDto.setShortUrl("recursive");

        mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_URL"))
                .andExpect(jsonPath("$.message").value("Url domain is not available"));
    }

    @Test
    void redirectByShort_ShouldRedirect_WhenUrlIsValid() throws Exception {
        Url url = new Url();
        url.setFullUrl("https://github.com");
        url.setShortUrl("github");
        url.setExpireDate(LocalDate.now().plusMonths(1));
        urlRepository.save(url);

        mockMvc.perform(get("/github"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("https://github.com"));
    }

    @Test
    void redirectByShort_ShouldReturn400_WhenUrlDoesNotExist() throws Exception {
        mockMvc.perform(get("/notexists"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_URL"))
                .andExpect(jsonPath("$.message").value("Url is not exist"));
    }

    @Test
    void redirectByShort_ShouldReturn400_WhenUrlIsExpired() throws Exception {
        Url url = new Url();
        url.setFullUrl("https://github.com");
        url.setShortUrl("expiredlink");
        url.setExpireDate(LocalDate.now().minusDays(5));
        urlRepository.save(url);

        mockMvc.perform(get("/expiredlink"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_URL"))
                .andExpect(jsonPath("$.message").value("Short Url is expired"));
    }
    @Test
    void createShortUrl_ShouldAutoGenerateShortUrl_WhenNotProvided() throws Exception {
        UrlCreateRequestDto requestDto = new UrlCreateRequestDto();
        requestDto.setFullUrl("https://spring.io/projects/spring-boot");
        requestDto.setExpiresInMonths(3);

        String responseContent = mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(responseContent.startsWith("http://test-domain.com/"));

        String generatedShortUrl = responseContent.replace("http://test-domain.com/", "");
        assertEquals(5, generatedShortUrl.length());

        assertTrue(urlRepository.existsUrlByShortUrl(generatedShortUrl));
        Url savedUrl = urlRepository.findByShortUrl(generatedShortUrl);
        assertEquals("https://spring.io/projects/spring-boot", savedUrl.getFullUrl());
        assertEquals(LocalDate.now().plusMonths(3), savedUrl.getExpireDate());
    }
}