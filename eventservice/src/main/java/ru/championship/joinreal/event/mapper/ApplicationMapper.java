package ru.championship.joinreal.event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.application.ApplicationDTO;
import ru.championship.joinreal.event.entity.Application;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(source = "applicantId", target = "userId")
    ApplicationDTO toDTO(Application application);
}