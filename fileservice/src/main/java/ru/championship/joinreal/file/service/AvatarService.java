package ru.championship.joinreal.file.service;

import io.minio.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.file.config.MinioConfig;
import ru.championship.joinreal.file.exception.FileStorageException;
import ru.championship.joinreal.file.model.File;
import ru.championship.joinreal.file.model.ImageContentType;
import ru.championship.joinreal.file.repository.FileRepository;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AvatarService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final FileRepository fileRepository;
    private final FileValidator fileValidator;

    @Transactional
    public void uploadAvatar(Long userId, byte[] data) {
        ImageContentType contentType = ImageContentType.fromMimeType(fileValidator.validate(data));
        deleteAvatar(userId);

        String objectName = userId + "_" + UUID.randomUUID();

        try {
            ensureBucketExists();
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

            File file = File.builder()
                    .id(objectName)
                    .contentType(contentType)
                    .size((long) data.length)
                    .ownerId(userId)
                    .build();
            fileRepository.save(file);
            log.info("Avatar uploaded for user {}", userId);
        } catch (Exception e) {
            throw new FileStorageException("Failed to upload avatar", e);
        }
    }

    @Transactional()
    public byte[] getAvatar(Long userId) {
        File file = fileRepository.findByOwnerId(userId)
                .orElseThrow(() -> new FileStorageException("Avatar not found for user " + userId));
        try {
            log.info("Avatar gotten for user {}", userId);
            try (InputStream is = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioConfig.getBucket())
                            .object(file.getId())
                            .build())) {
                return is.readAllBytes();
            }
        } catch (Exception e) {
            throw new FileStorageException("Failed to download avatar", e);
        }
    }

    @Transactional
    public void deleteAvatar(Long userId) {
        fileRepository.findByOwnerId(userId).ifPresent(file -> {
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(minioConfig.getBucket())
                                .object(file.getId())
                                .build());
                fileRepository.delete(file);
                log.info("Avatar deleted for user {}", userId);
            } catch (Exception e) {
                throw new FileStorageException("Failed to delete avatar", e);
            }
        });
    }

    @Transactional()
    public ImageContentType getContentType(Long userId) {
        return fileRepository.findByOwnerId(userId)
                .map(File::getContentType)
                .orElse(null);
    }

    private void ensureBucketExists() throws Exception {
        boolean found = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build());

        if (!found) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build());
            log.info("Bucket created: {}", minioConfig.getBucket());
        }
    }
}
