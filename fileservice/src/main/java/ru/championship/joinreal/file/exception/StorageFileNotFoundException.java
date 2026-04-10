package ru.championship.joinreal.file.exception;

import org.springframework.http.HttpStatus;

public class StorageFileNotFoundException extends FileStorageException {
    public StorageFileNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
