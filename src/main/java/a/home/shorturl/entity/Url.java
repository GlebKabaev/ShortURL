package a.home.shorturl.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


@Entity
@Table(name = "Url")
@Getter
@Setter
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_url")
    private String fullUrl;
    @Column(name = "short_url",unique = true)
    private String shortUrl;
    @Column(name = "expire_date")
    private LocalDate expireDate;
}
