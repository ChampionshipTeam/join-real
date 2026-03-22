package ru.championship.joinreal.auth.dto;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
}
