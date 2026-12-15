package software.ulpgc.kata3.client.exceptions;

import java.net.URI;

public class HttpStatusException extends ServiceException {
    private final int statusCode;

    public HttpStatusException(int statusCode, URI uri) {
        super("El servicio respondió con HTTP " + statusCode + " en " + uri, null);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}