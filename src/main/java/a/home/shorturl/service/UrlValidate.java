package a.home.shorturl.service;

import a.home.shorturl.repository.UrlRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class UrlValidate {
    protected final UrlRepository urlRepository;
    public abstract void validateExistByShortName(String shortname);

}
