package ru.championship.joinreal.event.service.kafka;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;

@RequiredArgsConstructor
@Getter
public class EventCreatedApplication {
    private final long applicationId;
    private final ApplicationStatus applicationStatus;
    private final ApplicationMessageDTO applicationMessage;
}
