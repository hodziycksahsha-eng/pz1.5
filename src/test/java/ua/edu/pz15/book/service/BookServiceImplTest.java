package ua.edu.pz15.book.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.pz15.book.domain.Book;
import ua.edu.pz15.book.dto.*;
import ua.edu.pz15.book.repository.BookRepository;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceImplTest {
    private BookRepository repository;
    private BookMapper mapper;
    private BookService service;
    private final Book book = new Book(1L, "Dune", "Frank Herbert", 412);
    private final BookDetailsDto details = new BookDetailsDto(1L, "Dune", "Frank Herbert", 412);
    private final BookRequest request = new BookRequest("Dune", "Frank Herbert", 412);

    @BeforeEach
    void setUp() {
        repository = mock(BookRepository.class);
        mapper = mock(BookMapper.class);
        service = new BookServiceImpl(repository, mapper);
    }

    @Test
    void findAllReturnsSummaries() {
        BookSummaryDto summary = new BookSummaryDto(1L, "Dune", "Frank Herbert");
        when(repository.findAll()).thenReturn(List.of(book));
        when(mapper.toSummary(book)).thenReturn(summary);
        assertThat(service.findAll()).containsExactly(summary);
        verify(repository).findAll();
        verify(mapper).toSummary(book);
    }

    @Test
    void findAllReturnsEmptyList() {
        when(repository.findAll()).thenReturn(List.of());
        assertThat(service.findAll()).isEmpty();
        verifyNoInteractions(mapper);
    }

    @Test
    void findByIdExistingReturnsDetails() {
        when(repository.findById(1L)).thenReturn(Optional.of(book));
        when(mapper.toDetails(book)).thenReturn(details);
        assertThat(service.findById(1L)).isEqualTo(details);
        verify(repository).findById(1L);
        verify(mapper).toDetails(book);
    }

    @Test
    void findByIdMissingThrows() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(BookNotFoundException.class).hasMessage("Book with id 99 not found");
        verifyNoInteractions(mapper);
    }

    @Test
    void createSavesAndReturnsAssignedId() {
        Book unsaved = new Book(null, "Dune", "Frank Herbert", 412);
        when(mapper.toEntity(request, null)).thenReturn(unsaved);
        when(repository.save(unsaved)).thenReturn(book);
        when(mapper.toDetails(book)).thenReturn(details);
        assertThat(service.create(request)).isEqualTo(details);
        verify(repository).save(unsaved);
        verify(mapper).toDetails(book);
    }

    @Test
    void updateExistingPreservesIdAndSaves() {
        BookRequest changed = new BookRequest("Dune revised", "Frank Herbert", 420);
        Book updated = new Book(1L, "Dune revised", "Frank Herbert", 420);
        BookDetailsDto result = new BookDetailsDto(1L, "Dune revised", "Frank Herbert", 420);
        when(repository.findById(1L)).thenReturn(Optional.of(book));
        when(mapper.toEntity(changed, 1L)).thenReturn(updated);
        when(repository.save(updated)).thenReturn(updated);
        when(mapper.toDetails(updated)).thenReturn(result);
        assertThat(service.update(1L, changed)).isEqualTo(result);
        verify(repository).save(updated);
    }

    @Test
    void updateMissingThrowsAndDoesNotSave() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(99L, request)).isInstanceOf(BookNotFoundException.class);
        verify(repository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteExistingCallsRepository() {
        when(repository.deleteById(1L)).thenReturn(true);
        service.delete(1L);
        verify(repository).deleteById(1L);
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteMissingThrows() {
        when(repository.deleteById(99L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(BookNotFoundException.class);
        verify(repository).deleteById(99L);
    }
}
