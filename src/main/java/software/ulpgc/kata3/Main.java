package software.ulpgc.kata3;

import software.ulpgc.kata3.client.TodoClient;
import software.ulpgc.kata3.client.exceptions.HttpStatusException;
import software.ulpgc.kata3.client.exceptions.InvalidResponseException;
import software.ulpgc.kata3.client.exceptions.ServiceUnavailableException;
import software.ulpgc.kata3.model.CompletedSummary;
import software.ulpgc.kata3.model.Todo;
import software.ulpgc.kata3.output.JsonSummaryWriter;
import software.ulpgc.kata3.transform.CompletedFilter;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class Main {
    private static final String DEFAULT_URL = "https://jsonplaceholder.typicode.com/todos";
    private static final String DEFAULT_OUTPUT = "output/completed_todos.json";
    private static final int DEFAULT_TIMEOUT_SECONDS = 5;

    public static void main(String[] args) {
        URI url;
        Duration timeout;
        try {
            url = URI.create(args.length > 0 ? args[0] : DEFAULT_URL);
            if (url.getScheme() == null || !url.getScheme().matches("https?"))
                throw new IllegalArgumentException("La URL debe empezar por http:// o https://");
            int segundos = args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_TIMEOUT_SECONDS;
            if (segundos <= 0)
                throw new IllegalArgumentException("Los segundos deben ser mayores que 0");
            timeout = Duration.ofSeconds(segundos);
        } catch (IllegalArgumentException e) {
            System.err.println("[ARGUMENTOS] Uso: [url] [fichero de salida] [segundos]. " + e.getMessage());
            System.exit(5);
            return;
        }
        Path output = Path.of(args.length > 1 ? args[1] : DEFAULT_OUTPUT);

        TodoClient client = new TodoClient(url, timeout);
        CompletedFilter filter = new CompletedFilter();
        JsonSummaryWriter writer = new JsonSummaryWriter();

        try {
            List<Todo> todos = client.fetchTodos();
            CompletedSummary summary = filter.apply(todos);
            writer.write(summary, output);
            System.out.println("Recibidas " + todos.size() + " tareas, " + summary.total()
                    + " completadas. Resultado en " + output.toAbsolutePath());
        } catch (HttpStatusException e) {
            System.err.println("[ERROR HTTP] " + e.getMessage());
            System.exit(1);
        } catch (ServiceUnavailableException e) {
            System.err.println("[ERROR DE CONEXIÓN/TIMEOUT] " + e.getMessage());
            System.exit(2);
        } catch (InvalidResponseException e) {
            System.err.println("[JSON INVÁLIDO] " + e.getMessage());
            System.exit(3);
        } catch (IOException e) {
            System.err.println("[ERROR AL ESCRIBIR] No se pudo guardar " + output + ": " + e.getMessage());
            System.exit(4);
        }
    }
}