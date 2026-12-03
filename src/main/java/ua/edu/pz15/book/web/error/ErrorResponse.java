package ua.edu.pz15.book.web.error;

import java.util.List;

public record ErrorResponse(int status, String error, String message, List<Detail> details) {
    public record Detail(String field, String message) {}
}
