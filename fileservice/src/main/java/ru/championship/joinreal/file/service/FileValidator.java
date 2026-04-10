package ru.championship.joinreal.file.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import ru.championship.joinreal.file.exception.FileValidationException;
import ru.championship.joinreal.file.model.ImageContentType;

import java.util.Arrays;
import java.util.Set;

@Component
public class FileValidator {
    private static final long MAX_SIZE = 2 * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.copyOf(
            Arrays.stream(ImageContentType.values()).map(value -> value.mimeType).toList()
    );
    private final Tika tika = new Tika();

    public String validate(byte[] data) {

        if (data == null || data.length == 0) {
            throw new FileValidationException("File is empty");
        }
        if (data.length > MAX_SIZE) {
            throw new MaxUploadSizeExceededException(MAX_SIZE);
        }
        String mimeType = tika.detect(data);
        if (!ALLOWED_TYPES.contains(mimeType)) {
            throw new FileValidationException("Invalid file type: " + mimeType);
        }

        return mimeType;
    }
}
