package software.ulpgc.kata3.client.exceptions;

public class ServiceUnavailableException extends ServiceException {
    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}