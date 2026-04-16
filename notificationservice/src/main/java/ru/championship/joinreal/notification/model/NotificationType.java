package ru.championship.joinreal.notification.model;

import lombok.RequiredArgsConstructor;
import java.util.Arrays;

@RequiredArgsConstructor
public enum NotificationType {
    APPROVED_APPLICATION ("APPROVED"),
    REJECTED_APPLICATION ("REJECTED"),
    PENDING_APPLICATION ("PENDING"),
    OPEN_EVENT ("OPEN"),
    CLOSED_EVENT ("CLOSED"),
    CANCELLED_EVENT ("CANCELLED"),
    SUSPENDED_EVENT ("SUSPENDED"),
    SUBSCRIBED_USER("SUBSCRIBED");

    private final String status;

    public static NotificationType fromStatusString(String status) {
        if (status == null) {
            return null;
        }

        return Arrays.stream(values())
                .filter(type -> type.status.equals(status))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown status: " + status));
    }
}
