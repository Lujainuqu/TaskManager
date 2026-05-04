package taskmanager.api.Exception;

public class WeatherAPIException extends RuntimeException {
    public WeatherAPIException(String message, Throwable cause) {
        super(message, cause);
    }
}