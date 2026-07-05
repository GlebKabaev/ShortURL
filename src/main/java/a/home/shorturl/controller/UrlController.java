package a.home.shorturl.controller;

import a.home.shorturl.dto.UrlCreateRequestDto;
import a.home.shorturl.service.ShortUrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@RestController
@RequiredArgsConstructor
public class UrlController {
    private final ShortUrlService shortUrlService;

    @PostMapping("/api/v1/new")
    public String createShortUrl(@Valid @RequestBody UrlCreateRequestDto dto) {
        return shortUrlService.createUrl(dto);
    }

    @GetMapping("/{shortUrl}")
    public RedirectView redirectByShort(@PathVariable String shortUrl) {
        String redirectUrl = shortUrlService.redirect(shortUrl);
        return new RedirectView(redirectUrl);
    }
}
