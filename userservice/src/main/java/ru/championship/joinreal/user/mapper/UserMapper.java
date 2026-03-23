package ru.championship.joinreal.user.mapper;

import org.springframework.stereotype.Component;
import ru.championship.joinreal.user.dto.UserDTO;
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.entity.User;

@Component
public class UserMapper {

    public UserDTO toDTO(User user) {
        return toDTO(user, true);
    }

    public UserDTO toDTO(User user, boolean fullProfile) {
        if (user == null) return null;
        UserDTO dto = UserDTO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .accessStatus(user.getAccessStatus())
                .city(user.getCity())
                .birthDate(user.getBirthDate())
                .phoneNumber(user.getPhoneNumber())
                .aboutMe(user.getAboutMe())
                .contactDetails(user.getContactDetails())
                .build();

        if (!fullProfile) {
            dto.setPhoneNumber(null);
            dto.setContactDetails(null);
        }

        return dto;
    }

    public User toEntity(UserRequest userRequest) {
        if (userRequest == null) return null;
        return User.builder()
                .nickname(userRequest.getNickname())
                .accessStatus(userRequest.getAccessStatus())
                .city(userRequest.getCity())
                .birthDate(userRequest.getBirthDate())
                .phoneNumber(userRequest.getPhoneNumber())
                .aboutMe(userRequest.getAboutMe())
                .contactDetails(userRequest.getContactDetails())
                .build();
    }

    public void updateEntity(User user, UserRequest userRequest) {
        if (userRequest == null) return;
        user.setNickname(userRequest.getNickname());
        user.setAccessStatus(userRequest.getAccessStatus());
        user.setCity(userRequest.getCity());
        user.setBirthDate(userRequest.getBirthDate());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        user.setAboutMe(userRequest.getAboutMe());
        user.setContactDetails(userRequest.getContactDetails());
    }

    public void patchEntity(User user, UserRequest userRequest) {
        if (userRequest == null) return;
        if (userRequest.getNickname() != null) user.setNickname(userRequest.getNickname());
        if (userRequest.getAccessStatus() != null) user.setAccessStatus(userRequest.getAccessStatus());
        if (userRequest.getCity() != null) user.setCity(userRequest.getCity());
        if (userRequest.getBirthDate() != null) user.setBirthDate(userRequest.getBirthDate());
        if (userRequest.getPhoneNumber() != null) user.setPhoneNumber(userRequest.getPhoneNumber());
        if (userRequest.getAboutMe() != null) user.setAboutMe(userRequest.getAboutMe());
        if (userRequest.getContactDetails() != null) user.setContactDetails(userRequest.getContactDetails());
    }
}
