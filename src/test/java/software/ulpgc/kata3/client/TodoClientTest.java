package software.ulpgc.kata3.client;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.kata3.client.exceptions.HttpStatusException;
import software.ulpgc.kata3.client.exceptions.InvalidResponseException;
import software.ulpgc.kata3.client.exceptions.ServiceUnavailableException;
import software.ulpgc.kata3.model.Todo;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TodoClientTest {
    private HttpServer server;
    private URI base;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/ok", ex -> reply(ex, 200,
                "[{\"id\":1,\"userId\":7,\"title\":\"The Island\",\"completed\":true}]"));
        server.createContext("/err", ex -> reply(ex, 500, ""));
        server.createContext("/bad", ex -> reply(ex, 200, "{roto"));
        server.createContext("/slow", ex -> {
            try { Thread.sleep(3000); } catch (InterruptedException ignored) { }
            reply(ex, 200, "[]");
        });
        server.start();
        base = URI.create("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private static void reply(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) ex.getResponseBody().write(bytes);
        ex.close();
    }

    private TodoClient client(String path, int seconds) {
        return new TodoClient(base.resolve(path), Duration.ofSeconds(seconds));
    }

    @Test void leeLasTareasYElUserId() {
        assertEquals(List.of(new Todo(1, 7, "The Island", true)), client("/ok", 2).fetchTodos());
    }

    @Test void estadoDistintoDe2xx() {
        HttpStatusException e = assertThrows(HttpStatusException.class, () -> client("/err", 2).fetchTodos());
        assertEquals(500, e.getStatusCode());
    }

    @Test void jsonRoto() {
        assertThrows(InvalidResponseException.class, () -> client("/bad", 2).fetchTodos());
    }

    @Test void tiempoAgotado() {
        assertThrows(ServiceUnavailableException.class, () -> client("/slow", 1).fetchTodos());
    }

    @Test void conexionRechazada() throws IOException {
        int closedPort;
        try (ServerSocket s = new ServerSocket(0)) { closedPort = s.getLocalPort(); }
        TodoClient client = new TodoClient(URI.create("http://localhost:" + closedPort + "/todos"), Duration.ofSeconds(2));
        assertThrows(ServiceUnavailableException.class, client::fetchTodos);
    }
}