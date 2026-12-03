package ua.edu.pz15.book.service;

import ua.edu.pz15.book.dto.*;
import java.util.List;

public interface BookService {
    List<BookSummaryDto> findAll();
    BookDetailsDto findById(Long id);
    BookDetailsDto create(BookRequest request);
    BookDetailsDto update(Long id, BookRequest request);
    void delete(Long id);
}
