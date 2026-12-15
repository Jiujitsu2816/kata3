package katas.sofware.ulpgc.client.exceptions;

import java.net.URI;
import java.security.Provider;

public class HttpStatusException extends ServiceException {
    private final int statusCode;
    public HttpStatusException(int statusCode, URI uri) {

        super("El servicio respondio con HTTP " + statusCode + " en " + uri, null);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
