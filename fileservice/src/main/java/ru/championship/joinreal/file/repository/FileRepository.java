package ru.championship.joinreal.file.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.file.model.File;

import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<File, String> {
    Optional<File> findByOwnerId(Long userId);
    void deleteByOwnerId(Long userId);
}
