package ru.championship.joinreal.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthInfoResponse {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("roles")
    private List<String> roles;
}
