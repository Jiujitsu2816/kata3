package katas.sofware.ulpgc.client.exceptions;

public class InvalidResponseExeption extends ServiceException {
    public InvalidResponseExeption(String message, Throwable cause) {
        super(message, cause);
    }
}
