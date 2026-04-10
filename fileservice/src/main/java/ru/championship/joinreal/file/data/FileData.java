package ru.championship.joinreal.file.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.championship.joinreal.file.model.StorageFile;

@AllArgsConstructor
@Getter
public class FileData {
    private final StorageFile storageFile;
    private final byte[] fileInBytes;
}
