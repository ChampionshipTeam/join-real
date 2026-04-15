package ru.championship.joinreal.file.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.file.model.StorageFile;

@Repository
public interface FileRepository extends JpaRepository<StorageFile, String> {
}
