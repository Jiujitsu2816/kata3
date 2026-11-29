package katas.sofware.ulpgc;
import katas.sofware.ulpgc.client.AllClient;
import katas.sofware.ulpgc.client.exceptions.HttpStatusException;
import katas.sofware.ulpgc.client.exceptions.InvalidResponseExeption;
import katas.sofware.ulpgc.client.exceptions.UnavalibleExeption;
import katas.sofware.ulpgc.model.All;
import katas.sofware.ulpgc.model.CompletedSummary;
import katas.sofware.ulpgc.output.FileWriter;
import katas.sofware.ulpgc.transform.CompletedFilter;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class main {

    private static final String DEFAULT_URL = "https://jsonplaceholder.typicode.com/todos";
    private static final String DEFAULT_OUTPUT = "output/completed_todos.json";
    private static final int DEFAULT_TIMEOUT_SECONDS = 5;

    public static void main(String[] args) {
        // 1. Configuración: argumentos opcionales con valores por defecto
        URI url = URI.create(args.length > 0 ? args[0] : DEFAULT_URL);
        Path output = Path.of(args.length > 1 ? args[1] : DEFAULT_OUTPUT);
        Duration timeout = Duration.ofSeconds(args.length > 2 ? Integer.parseInt(args[2]) : DEFAULT_TIMEOUT_SECONDS);

        // 2. Composición: se crean las piezas
        AllClient client = new AllClient(url, timeout);
        CompletedFilter filter = new CompletedFilter();
        FileWriter writer = new FileWriter();

        // 3. Flujo: consultar → transformar → guardar
        try {
            List<All> todos = client.fetchTodos();
            CompletedSummary summary = filter.apply(todos);
            writer.write(summary, output);
            System.out.println("Recibidas " + todos.size() + " tareas, " + summary.total()
                    + " completadas. Resultado en " + output.toAbsolutePath());

        } catch (HttpStatusException e) {
            System.err.println("[ERROR HTTP] " + e.getMessage());
            System.exit(1);
        } catch (UnavalibleExeption e) {
            System.err.println("[ERROR DE CONEXIÓN/TIMEOUT] " + e.getMessage());
            System.exit(2);
        } catch (InvalidResponseExeption e) {
            System.err.println("[JSON INVÁLIDO] " + e.getMessage());
            System.exit(3);
        } catch (IOException e) {
            System.err.println("[ERROR AL ESCRIBIR] No se pudo guardar " + output + ": " + e.getMessage());
            System.exit(4);
        }
    }
}