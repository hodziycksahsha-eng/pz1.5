package ua.edu.pz15.book.service;

import org.springframework.stereotype.Component;
import ua.edu.pz15.book.domain.Book;
import ua.edu.pz15.book.dto.*;

@Component
public class BookMapper {
    public Book toEntity(BookRequest request, Long id) {
        return new Book(id, request.title(), request.author(), request.pages());
    }

    public BookSummaryDto toSummary(Book book) {
        return new BookSummaryDto(book.id(), book.title(), book.author());
    }

    public BookDetailsDto toDetails(Book book) {
        return new BookDetailsDto(book.id(), book.title(), book.author(), book.pages());
    }
}
