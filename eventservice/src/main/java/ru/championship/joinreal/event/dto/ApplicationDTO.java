package ru.championship.joinreal.event.dto;

import lombok.*;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDTO {
    private Long id;
    private Long eventId;
    private Long userId;
    private ApplicationStatus status;
    private String comment;
    private Instant createdAt;
}