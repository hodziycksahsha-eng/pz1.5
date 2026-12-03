package ua.edu.pz15.book.service;

import org.springframework.stereotype.Service;
import ua.edu.pz15.book.domain.Book;
import ua.edu.pz15.book.dto.*;
import ua.edu.pz15.book.repository.BookRepository;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {
    private final BookRepository repository;
    private final BookMapper mapper;

    public BookServiceImpl(BookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<BookSummaryDto> findAll() {
        return repository.findAll().stream().map(mapper::toSummary).toList();
    }

    @Override
    public BookDetailsDto findById(Long id) {
        return mapper.toDetails(requireBook(id));
    }

    @Override
    public BookDetailsDto create(BookRequest request) {
        Book saved = repository.save(mapper.toEntity(request, null));
        return mapper.toDetails(saved);
    }

    @Override
    public BookDetailsDto update(Long id, BookRequest request) {
        requireBook(id);
        return mapper.toDetails(repository.save(mapper.toEntity(request, id)));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) throw new BookNotFoundException(id);
    }

    private Book requireBook(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
