package ru.championship.joinreal.file.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_files")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserFile {
    @EmbeddedId
    private UserFileId id;

    @Column(name = "bucket_name", nullable = false)
    private String bucketName;
}
