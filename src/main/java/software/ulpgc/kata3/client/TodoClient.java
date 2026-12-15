package software.ulpgc.kata3.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.kata3.client.exceptions.HttpStatusException;
import software.ulpgc.kata3.client.exceptions.InvalidResponseException;
import software.ulpgc.kata3.client.exceptions.ServiceUnavailableException;
import software.ulpgc.kata3.model.Todo;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class TodoClient {
    private static final Type TODO_LIST = new TypeToken<List<Todo>>() {}.getType();

    private final URI uri;
    private final Duration timeout;
    private final HttpClient http;
    private final Gson gson = new Gson();

    public TodoClient(URI uri, Duration timeout) {
        this.uri = uri;
        this.timeout = timeout;
        this.http = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
    }

    public List<Todo> fetchTodos() {
        return parse(get());
    }

    private String get() {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new ServiceUnavailableException(
                    "Tiempo de espera agotado (" + timeout.toSeconds() + " s) en " + uri, e);
        } catch (IOException e) {
            throw new ServiceUnavailableException("No se pudo conectar con " + uri + ": " + e, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceUnavailableException("Petición interrumpida", e);
        }

        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new HttpStatusException(status, uri);
        }
        return response.body();
    }

    private List<Todo> parse(String body) {
        try {
            List<Todo> todos = gson.fromJson(body, TODO_LIST);
            if (todos == null) {
                throw new InvalidResponseException("La respuesta llegó vacía", null);
            }
            return todos;
        } catch (JsonParseException e) {
            throw new InvalidResponseException("La respuesta no es un JSON válido: " + e.getMessage(), e);
        }
    }
}