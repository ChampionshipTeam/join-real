package ru.championship.joinreal.file.service;

import io.minio.*;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.file.config.MinioConfig;
import ru.championship.joinreal.file.data.FileData;
import ru.championship.joinreal.file.exception.FileStorageException;
import ru.championship.joinreal.file.exception.FileStorageInternalException;
import ru.championship.joinreal.file.exception.StorageFileNotFoundException;
import ru.championship.joinreal.file.model.StorageFile;
import ru.championship.joinreal.file.model.ImageContentType;
import ru.championship.joinreal.file.model.UserFile;
import ru.championship.joinreal.file.model.UserFileId;
import ru.championship.joinreal.file.repository.FileRepository;
import ru.championship.joinreal.file.repository.UserFileRepository;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AvatarService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final FileRepository fileRepository;
    private final UserFileRepository userFileRepository;
    private final FileValidator fileValidator;

    @PostConstruct
    public void init() {
        try {
            ensureBucketExists();
        } catch (Exception e) {
            log.error("Failed to create bucket: {}", minioConfig.getBucket(), e);
        }
    }

    @Transactional
    public void uploadAvatar(Long userId, byte[] data) {
        ImageContentType contentType = ImageContentType.fromMimeType(fileValidator.validate(data));

        try {
            deleteAvatar(userId);
        } catch (FileStorageException e) {
            log.info(e.getMessage());
        }

        String objectName = userId + "_" + UUID.randomUUID();

        try {
            try (InputStream is = new ByteArrayInputStream(data)) {
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(minioConfig.getBucket())
                                .object(objectName)
                                .stream(is, data.length, -1)
                                .contentType(contentType.mimeType)
                                .build()
                );
            }

            StorageFile storageFile = StorageFile.builder()
                    .id(objectName)
                    .contentType(contentType)
                    .size((long) data.length)
                    .build();

            UserFile userFile = new UserFile(
                    new UserFileId(userId, objectName),
                    minioConfig.getBucket()
            );

            fileRepository.save(storageFile);
            userFileRepository.save(userFile);
            log.info("Avatar uploaded for user {}", userId);
        } catch (Exception e) {
            throw new FileStorageInternalException("Failed to upload avatar ", e);
        }
    }

    @Transactional()
    public FileData getAvatar(Long userId) {
        UserFile userFile = getAvatarFileIdForUser(userId);
        String fileName = userFile.getId().getFileId();

        StorageFile storageFile = fileRepository.findById(fileName)
                .orElseThrow(() -> new StorageFileNotFoundException("Avatar not found for user " + userId));
        try {
            log.info("Avatar gotten for user {}", userId);
            try (InputStream is = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(storageFile.getId())
                            .build())) {
                return new FileData(storageFile, is.readAllBytes());
            }
        } catch (Exception e) {
            throw new FileStorageInternalException("Failed to download avatar", e);
        }
    }

    @Transactional
    public void deleteAvatar(Long userId) {
        UserFile userFile = getAvatarFileIdForUser(userId);
        String fileId = userFile.getId().getFileId();

        fileRepository.findById(fileId).ifPresent(storageFile -> {
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(minioConfig.getBucket())
                                .object(storageFile.getId())
                                .build());

                userFileRepository.delete(userFile);
                fileRepository.delete(storageFile);
                log.info("Avatar deleted for user {}", userId);
            } catch (Exception e) {
                throw new FileStorageInternalException("Failed to delete avatar", e);
            }
        });
    }

    private UserFile getAvatarFileIdForUser(Long userId) {
        List<UserFile> userFiles = userFileRepository
                .findById_UserIdAndBucketName(userId, minioConfig.getBucket());

        if (userFiles.isEmpty()) {
            throw new StorageFileNotFoundException("Avatar not found for user " + userId);
        }

        return userFiles.get(0);
    }

    public void ensureBucketExists() throws Exception {
        boolean found = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build());

        if (!found) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build());
            log.info("Bucket created: {}", minioConfig.getBucket());
        }
    }
}
