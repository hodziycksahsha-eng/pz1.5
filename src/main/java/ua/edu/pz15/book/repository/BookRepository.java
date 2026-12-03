package ua.edu.pz15.book.repository;

import ua.edu.pz15.book.domain.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();
    Optional<Book> findById(Long id);
    Book save(Book book);
    boolean deleteById(Long id);
}
