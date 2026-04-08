package ru.championship.joinreal.file.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.championship.joinreal.file.model.File;

@AllArgsConstructor
@Getter
public class FileData {
    private final File file;
    private final byte[] fileInBytes;
}
