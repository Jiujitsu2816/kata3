package software.ulpgc.kata3.transform;

import org.junit.jupiter.api.Test;
import software.ulpgc.kata3.model.CompletedSummary;
import software.ulpgc.kata3.model.Todo;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompletedFilterTest {
    private final CompletedFilter filter = new CompletedFilter();

    @Test void filtraLasCompletadas() {
        var todos = List.of(new Todo(1, 1, "The Island", true), new Todo(2, 1, "Nope", false));
        assertEquals(new CompletedSummary(List.of("The Island"), 1), filter.apply(todos));
    }

    @Test void listaVaciaDaResumenVacio() {
        assertEquals(new CompletedSummary(List.of(), 0), filter.apply(List.of()));
    }
}