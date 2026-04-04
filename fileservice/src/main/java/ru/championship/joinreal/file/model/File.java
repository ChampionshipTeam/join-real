package ru.championship.joinreal.file.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "files")
@NoArgsConstructor
@Getter
@Setter
public class File {
    @Id
    private String id;

    @Column(name = "original_name")
    private String originalName;

    @Column(name = "content_type")
    @Enumerated(EnumType.STRING)
    private ImageContentType contentType;

    @Column(name = "size")
    private Long size;

    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}
