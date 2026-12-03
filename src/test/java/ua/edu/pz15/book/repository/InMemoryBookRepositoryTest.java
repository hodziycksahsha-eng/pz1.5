package ua.edu.pz15.book.repository;

import org.junit.jupiter.api.Test;
import ua.edu.pz15.book.domain.Book;
import static org.assertj.core.api.Assertions.*;

class InMemoryBookRepositoryTest {
    @Test
    void completeLifecycleInMemory() {
        BookRepository repository = new InMemoryBookRepository();
        assertThat(repository.findAll()).isEmpty();
        Book first = repository.save(new Book(null, "Dune", "Frank Herbert", 412));
        Book second = repository.save(new Book(null, "Foundation", "Isaac Asimov", 255));
        assertThat(first.id()).isNotNull().isNotEqualTo(second.id());
        assertThat(repository.findAll()).containsExactly(first, second);
        assertThat(repository.findById(first.id())).contains(first);
        Book updated = repository.save(new Book(first.id(), "Dune revised", "Frank Herbert", 420));
        assertThat(repository.findById(first.id())).contains(updated);
        assertThat(repository.deleteById(first.id())).isTrue();
        assertThat(repository.deleteById(first.id())).isFalse();
        assertThat(repository.findById(first.id())).isEmpty();
    }
}
