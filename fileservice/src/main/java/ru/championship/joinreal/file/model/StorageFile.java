package ru.championship.joinreal.file.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "files")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class StorageFile {
    @Id
    private String id;

    @Column(name = "content_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ImageContentType contentType;

    @Column(name = "size", nullable = false)
    private Long size;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    private void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }
}
