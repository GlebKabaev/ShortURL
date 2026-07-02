package a.home.shorturl.controller;

import a.home.shorturl.dto.UrlCreateRequestDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class UrlController {

    @PostMapping("/api/v1/new")
    public String createShortUrl(@Valid UrlCreateRequestDto dto) {
        return "";
    }

    @GetMapping("/{shortUrl}")
    public String redirectByShort( @PathVariable String shortUrl) {
        return "";
    }
}
