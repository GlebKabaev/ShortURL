package a.home.shorturl.repository;

import a.home.shorturl.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UrlRepository extends JpaRepository<Url,Long> {
    boolean existsUrlByShortUrl(String shortUrl);

    Url findByShortUrl(String shortUrl);
}
