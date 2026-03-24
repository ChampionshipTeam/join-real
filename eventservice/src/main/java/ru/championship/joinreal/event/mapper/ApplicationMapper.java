package ru.championship.joinreal.event.mapper;

import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.dto.ApplicationDTO;
import ru.championship.joinreal.event.entity.Application;

@Component
public class ApplicationMapper {
    public ApplicationDTO toDTO(Application app) {
        if (app == null) return null;
        return ApplicationDTO.builder()
                .id(app.getId())
                .eventId(app.getEventId())
                .userId(app.getApplicantId())
                .status(app.getStatus())
                .comment(app.getComment())
                .createdAt(app.getCreatedAt())
                .build();
    }
}