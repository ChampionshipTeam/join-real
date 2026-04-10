package ru.championship.joinreal.file.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.file.model.UserFile;
import ru.championship.joinreal.file.model.UserFileId;

import java.util.List;

public interface UserFileRepository extends JpaRepository<UserFile, UserFileId> {
    List<UserFile> findById_UserIdAndBucketName(long userId, String bucketName);
}
