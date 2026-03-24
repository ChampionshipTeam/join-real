package ru.championship.joinreal.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class ApplicationListResponse {
    private List<ApplicationDTO> applications;
}