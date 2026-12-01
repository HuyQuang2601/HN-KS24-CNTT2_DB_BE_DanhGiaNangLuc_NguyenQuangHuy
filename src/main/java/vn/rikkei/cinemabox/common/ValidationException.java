package vn.rikkei.cinemabox.common;

import java.util.List;

public class ValidationException extends RuntimeException {
    private final List<ApiError.FieldViolation> details;

    public ValidationException(List<ApiError.FieldViolation> details) {
        super("Dữ liệu không hợp lệ");
        this.details = details;
    }

    public List<ApiError.FieldViolation> getDetails() {
        return details;
    }
}
