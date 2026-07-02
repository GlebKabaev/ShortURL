package a.home.shorturl.exception;

public class UrlNotValidException extends RuntimeException {
    public UrlNotValidException(String message) {
        super(message);
    }
}