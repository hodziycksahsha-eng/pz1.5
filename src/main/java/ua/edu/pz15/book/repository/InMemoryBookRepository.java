package ua.edu.pz15.book.repository;

import org.springframework.stereotype.Repository;
import ua.edu.pz15.book.domain.Book;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository implements BookRepository {
    private final ConcurrentMap<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public List<Book> findAll() {
        return books.values().stream().sorted(Comparator.comparing(Book::id)).toList();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public Book save(Book book) {
        Long id = book.id() == null ? sequence.incrementAndGet() : book.id();
        sequence.accumulateAndGet(id, Math::max);
        Book saved = new Book(id, book.title(), book.author(), book.pages());
        books.put(id, saved);
        return saved;
    }

    @Override
    public boolean deleteById(Long id) {
        return books.remove(id) != null;
    }
}
