package katas.sofware.ulpgc.transform;

import katas.sofware.ulpgc.model.All;
import katas.sofware.ulpgc.model.CompletedSummary;

import java.util.List;

public class CompletedFilter {
    public CompletedSummary apply(List<All> todos) {
        List<String> titles = todos.stream()
                .filter(All::completed)
                .map(All::title)
                .toList();
        return new CompletedSummary(titles, titles.size());
    }
}
