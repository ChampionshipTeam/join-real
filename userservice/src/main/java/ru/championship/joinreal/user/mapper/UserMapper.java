package ru.championship.joinreal.user.mapper;

import org.mapstruct.*;
import ru.championship.joinreal.user.dto.UserDTO;
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.entity.AccessStatus;
import ru.championship.joinreal.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDTO(User user);

    @Mapping(target = "phoneNumber", ignore = true)
    @Mapping(target = "contactDetails", ignore = true)
    UserDTO toPublicDTO(User user);

    default UserDTO toDTO(User user, boolean fullProfile) {
        if (user == null) return null;
        return fullProfile ? toDTO(user) : toPublicDTO(user);
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accessStatus", expression = "java(ru.championship.joinreal.user.entity.AccessStatus.UNBLOCKED)")
    User toEntity(UserRequest userRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accessStatus", ignore = true)
    void updateEntity(@MappingTarget User user, UserRequest userRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accessStatus", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchEntity(@MappingTarget User user, UserRequest userRequest);
}
