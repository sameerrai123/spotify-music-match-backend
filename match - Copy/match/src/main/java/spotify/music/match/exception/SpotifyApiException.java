package spotify.music.match.exception;

public class SpotifyApiException extends RuntimeException {
    public SpotifyApiException(String message) {
        super(message);
    }
    public SpotifyApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
