package ru.championship.joinreal.event.dto.creatorsub;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.championship.joinreal.event.dto.creatorsub.CreatorSubscriptionDTO;

import java.util.List;

@Getter
@AllArgsConstructor
public class CreatorSubscriptionListResponse {
    private final List<CreatorSubscriptionDTO> subscriptions;
}
