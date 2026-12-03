package ua.edu.pz15.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Author is required") String author,
        @NotNull(message = "Pages are required")
        @Positive(message = "Pages must be positive") Integer pages
) {}
