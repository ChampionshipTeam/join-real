package ru.championship.joinreal.file.exception;

import org.springframework.http.HttpStatus;

public class FileValidationException extends FileStorageException {
    public FileValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
