package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegisterRequest {
    private String login;
    private String password;
    @JsonProperty("user-info")
    private UserInfoDTO userInfo;
}
