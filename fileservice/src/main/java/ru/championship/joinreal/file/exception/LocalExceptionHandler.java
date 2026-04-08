package ru.championship.joinreal.file.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import ru.championship.joinreal.common.dto.ErrorResponse;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class LocalExceptionHandler {

    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ErrorResponse> handleFileStorageException(FileStorageException ex, HttpServletRequest request) {
        String message = ex.getMessage();

        log.error("Method storage failed for request {}: {}", request.getRequestURI(), message);

        int errorStatus = 400;
        String errorType = "Bad Request";

        if (message.contains("not found")) {
            errorStatus = 404;
            errorType = "Not Found";
        } else if (message.contains("Failed")) {
            errorStatus = 500;
            errorType = "Internal Server Error";
        }

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(errorStatus)
                .error(errorType)
                .message(message)
                .path(request.getRequestURI())
                .build();
        return ResponseEntity.status(errorStatus).body(errorResponse);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        String message = ex.getMessage();

        log.error("Method loading failed for request {}: {}", request.getRequestURI(), message);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(400)
                .error("Bad Request")
                .message(message)
                .path(request.getRequestURI())
                .build();
        return ResponseEntity.status(400).body(errorResponse);
    }
}
