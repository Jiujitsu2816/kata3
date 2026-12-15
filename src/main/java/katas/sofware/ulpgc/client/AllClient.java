package katas.sofware.ulpgc.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import katas.sofware.ulpgc.client.exceptions.HttpStatusException;
import katas.sofware.ulpgc.client.exceptions.InvalidResponseExeption;
import katas.sofware.ulpgc.client.exceptions.UnavalibleExeption;
import katas.sofware.ulpgc.model.All;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class AllClient {
    private static final Type TODO_LIST = new TypeToken<List<All>>() {}.getType();

    private final URI uri;
    private final Duration timeout;
    private final HttpClient http;
    private final Gson gson = new Gson();

    public AllClient(URI uri, Duration timeout) {
        this.uri = uri;
        this.timeout = timeout;
        this.http = HttpClient.newBuilder()
                .connectTimeout(timeout)          // tiempo máximo para conectar
                .build();
    }

    public List<All> fetchTodos() {
        String body = get();
        return parse(body);
    }

    private String get() {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(timeout)                 // tiempo máximo esperando la respuesta
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new UnavalibleExeption(
                    "Tiempo de espera agotado (" + timeout.toSeconds() + " s) en " + uri, e);
        } catch (IOException e) {
            throw new UnavalibleExeption("No se pudo conectar con " + uri + ": " + e, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new UnavalibleExeption("Petición interrumpida", e);
        }

        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new HttpStatusException(status, uri);   // se comprueba ANTES de deserializar
        }
        return response.body();
    }

    private List<All> parse(String body) {
        try {
            List<All> todos = gson.fromJson(body, TODO_LIST);
            if (todos == null) {
                throw new InvalidResponseExeption("La respuesta llegó vacía", null);
            }
            return todos;
        } catch (JsonParseException e) {
            throw new InvalidResponseExeption("La respuesta no es un JSON válido: " + e.getMessage(), e);
        }
    }
}