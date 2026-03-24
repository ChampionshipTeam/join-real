package ru.championship.joinreal.event.dto;

import lombok.*;
import ru.championship.joinreal.event.entity.enums.EventStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventDTO {
    private Long id;
    private String title;
    private String city;
    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTimeApprox;
    private Integer requiredParticipants;
    private Long ownerId;
    private EventStatus status;
    private Visibility visibility;
    private List<String> tags;
    private Instant createdAt;
}