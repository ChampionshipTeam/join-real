package ru.championship.joinreal.user.dto;

import lombok.*;
import ru.championship.joinreal.user.entity.AccessStatus;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String nickname;
    private AccessStatus accessStatus;
    private String city;
    private LocalDate birthDate;
    private String phoneNumber;
    private String aboutMe;
    private String contactDetails;
}
