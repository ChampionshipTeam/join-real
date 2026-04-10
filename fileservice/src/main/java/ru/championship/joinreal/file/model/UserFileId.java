package ru.championship.joinreal.file.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class UserFileId implements Serializable {
    @Column(name = "user_id", nullable = false)
    private long userId;

    @Column(name = "file_id", nullable = false)
    private String fileId;
}
