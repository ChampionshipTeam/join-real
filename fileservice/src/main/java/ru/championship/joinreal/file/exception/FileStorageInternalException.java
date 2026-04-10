package ru.championship.joinreal.file.exception;

import org.springframework.http.HttpStatus;

public class FileStorageInternalException extends FileStorageException {
    public FileStorageInternalException(String message, Throwable throwable) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR, throwable);
    }
}
