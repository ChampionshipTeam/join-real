package ru.championship.joinreal.event.dto.creatorsub;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class SubscriberListResponse {
    private final List<CreatorSubscriptionInfoDTO> subscribers;
}
