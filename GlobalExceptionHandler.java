package com.abcbank.ekyc.onboarding.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;

/**
 * Bộ xử lý ngoại lệ toàn cục (Global Exception Handler).
 * Tự động bắt các Exception xảy ra trong Controller và format lại thành ErrorResponse chuẩn hóa.
 *
 * @author Senior Backend Developer
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý lỗi Validate dữ liệu đầu vào (Ví dụ: @NotBlank, @Email, @ValidCitizenId thất bại).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        
        // Trích xuất chi tiết lỗi của từng trường dữ liệu không hợp lệ
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request - Validation Failed",
                "Dữ liệu gửi lên không vượt qua bước kiểm tra định dạng.",
                errors
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi trùng lặp dữ liệu hoặc các lỗi logic nghiệp vụ do Service ném ra.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.CONFLICT.value(), // Trả về 409 Conflict cho trường hợp trùng lặp tài nguyên
                "Conflict - Business Rule Violation",
                ex.getMessage()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Bộ lọc bắt mọi lỗi không mong muốn khác từ hệ thống (RuntimeException, Database error...).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllUncaughtException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Đã xảy ra sự cố kỹ thuật hệ thống nội bộ. Vui lòng thử lại sau."
        );
        
        // Trong môi trường sản xuất thực tế, cần log StackTrace ở đây thông qua SLF4J/Logback
        // logger.error("Uncaught exception: ", ex);

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
