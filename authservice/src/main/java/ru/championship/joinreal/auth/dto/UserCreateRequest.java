package ru.championship.joinreal.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateRequest {
    private String nickname;
    private String accessStatus;
    private String city;
    private LocalDate birthDate;
    private String phoneNumber;
    private String aboutMe;
    private String contactDetails;
}
