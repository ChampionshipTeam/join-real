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
public class File {
    @Id
    private String id;

    @Column(name = "content_type")
    @Enumerated(EnumType.STRING)
    private ImageContentType contentType;

    @Column(name = "size")
    private Long size;

    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @PrePersist
    private void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }
}
