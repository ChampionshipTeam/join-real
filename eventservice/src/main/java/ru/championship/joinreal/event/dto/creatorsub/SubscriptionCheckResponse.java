package ru.championship.joinreal.event.dto.creatorsub;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SubscriptionCheckResponse {
    private final boolean isSubscribed;
}
