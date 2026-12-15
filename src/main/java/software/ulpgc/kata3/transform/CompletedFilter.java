package software.ulpgc.kata3.transform;

import software.ulpgc.kata3.model.CompletedSummary;
import software.ulpgc.kata3.model.Todo;

import java.util.List;

public class CompletedFilter {
    public CompletedSummary apply(List<Todo> todos) {
        List<String> titles = todos.stream()
                .filter(Todo::completed)
                .map(Todo::title)
                .toList();
        return new CompletedSummary(titles, titles.size());
    }
}