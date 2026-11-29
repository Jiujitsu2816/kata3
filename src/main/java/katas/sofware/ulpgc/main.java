package katas.sofware.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class main {
    record Todo(int id, int userId, String todo, boolean completed) {}
    record TodoPage(List<Todo> todos) {}
    record Summary(List<String> titles, int total) {}

    static  void main() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://dummyjson.com/todos?limit=0"))
                .timeout(Duration.ofSeconds(5))
                .build();
        String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();

        List<Todo> todos = new Gson().fromJson(body, TodoPage.class).todos();
        List<String> titles = todos.stream().filter(Todo::completed).map(Todo::todo).toList();

        String json = new GsonBuilder().setPrettyPrinting().create().toJson(new Summary(titles, titles.size()));
        Files.writeString(Path.of("Comletes.json"), json, StandardCharsets.UTF_8);

        System.out.println(titles.size() + " completadas de " + todos.size());
    }
}
