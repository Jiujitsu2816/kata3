package katas.sofware.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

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
    record Todo(int id, int userid, String todo, boolean completed){}
    record TodoPage(List<Todo> todos){}
    record Sumary(List<String> titles, int total){}


    public static void main() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://dummyjson.com/todos?limit=0")).timeout(Duration.ofSeconds(5)).build();
        String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();

        List<Todo> todos = new Gson().fromJson(body, TodoPage.class).todos();
        List<String> titles = todos.stream().filter(Todo::completed).map(Todo::todo).toList();
        String json = new GsonBuilder().setPrettyPrinting().create().toJson(new Sumary(titles, titles.size()));
        Files.writeString(Path.of("Gsonout.json"), json, StandardCharsets.UTF_8);

        System.out.println(titles.size() + " completadas de " + todos.size());

        }
    }

