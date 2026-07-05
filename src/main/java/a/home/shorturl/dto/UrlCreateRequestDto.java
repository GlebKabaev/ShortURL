package a.home.shorturl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UrlCreateRequestDto {

    @NotBlank(message = "Поле обязательно для заполнения")
    @URL(message = "Введите корректный URL-адрес")
    private String fullUrl;

    @Size(min = 5, max = 30, message = "Алиас должен содержать от 5 до 30 символов")
    @NotBlank(message = "Поле обязательно для заполнения")
    @Pattern(
            regexp = "^[a-zA-Z0-9_-]*$",
            message = "Алиас может содержать только латинские буквы, цифры, дефис и нижнее подчеркивание"
    )
    private String shortUrl;
}