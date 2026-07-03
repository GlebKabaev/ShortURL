package a.home.shorturl.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Entity
@Table(name = "Url")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_url")
    private String fullUrl;
    @Column(name = "short_url", unique = true)
    private String shortUrl;
    @Column(name = "expire_date")
    private LocalDate expireDate;
}
