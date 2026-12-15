package software.ulpgc.kata3.client.exceptions;

public class InvalidResponseException extends ServiceException {
    public InvalidResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}