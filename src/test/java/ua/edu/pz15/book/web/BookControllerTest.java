package ua.edu.pz15.book.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.edu.pz15.book.dto.*;
import ua.edu.pz15.book.service.BookNotFoundException;
import ua.edu.pz15.book.service.BookService;
import java.util.List;
import static org.hamcrest.Matchers.hasItems;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private BookService service;

    private static final String URL = "/api/books";
    private static final String VALID = """
            {"title":"Dune","author":"Frank Herbert","pages":412}
            """;
    private static final String INVALID = """
            {"title":" ","author":"","pages":0}
            """;
    private final BookRequest request = new BookRequest("Dune", "Frank Herbert", 412);
    private final BookDetailsDto details = new BookDetailsDto(1L, "Dune", "Frank Herbert", 412);

    @Test
    void getListReturns200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new BookSummaryDto(1L, "Dune", "Frank Herbert")));
        mockMvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Dune"));
    }

    @Test
    void getEmptyListReturns200() throws Exception {
        when(service.findAll()).thenReturn(List.of());
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getByIdReturns200() throws Exception {
        when(service.findById(1L)).thenReturn(details);
        mockMvc.perform(get(URL + "/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.author").value("Frank Herbert"))
                .andExpect(jsonPath("$.pages").value(412));
    }

    @Test
    void getMissingReturnsStructured404() throws Exception {
        when(service.findById(99L)).thenThrow(new BookNotFoundException(99L));
        mockMvc.perform(get(URL + "/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Book with id 99 not found"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void postValidReturns201() throws Exception {
        when(service.create(request)).thenReturn(details);
        mockMvc.perform(post(URL).contentType(APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Dune"));
        verify(service).create(request);
    }

    @Test
    void postInvalidReturnsStructured400() throws Exception {
        mockMvc.perform(post(URL).contentType(APPLICATION_JSON).content(INVALID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details[*].field", hasItems("title", "author", "pages")));
        verifyNoInteractions(service);
    }

    @Test
    void postMissingPagesReturns400() throws Exception {
        mockMvc.perform(post(URL).contentType(APPLICATION_JSON)
                        .content("{\"title\":\"Dune\",\"author\":\"Frank Herbert\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[*].field", hasItems("pages")));
        verifyNoInteractions(service);
    }

    @Test
    void putExistingReturns200() throws Exception {
        when(service.update(1L, request)).thenReturn(details);
        mockMvc.perform(put(URL + "/1").contentType(APPLICATION_JSON).content(VALID))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Dune"));
        verify(service).update(1L, request);
    }

    @Test
    void putMissingReturns404() throws Exception {
        when(service.update(99L, request)).thenThrow(new BookNotFoundException(99L));
        mockMvc.perform(put(URL + "/99").contentType(APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Book with id 99 not found"));
    }

    @Test
    void putInvalidReturns400() throws Exception {
        mockMvc.perform(put(URL + "/1").contentType(APPLICATION_JSON).content(INVALID))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
        verifyNoInteractions(service);
    }

    @Test
    void deleteExistingReturns204() throws Exception {
        mockMvc.perform(delete(URL + "/1")).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(service).delete(1L);
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        doThrow(new BookNotFoundException(99L)).when(service).delete(99L);
        mockMvc.perform(delete(URL + "/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Book with id 99 not found"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post(URL).contentType(APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details[0].field").value("body"));
        verifyNoInteractions(service);
    }

    @Test
    void invalidIdReturns400() throws Exception {
        mockMvc.perform(get(URL + "/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details[0].field").value("id"));
        verifyNoInteractions(service);
    }
}
