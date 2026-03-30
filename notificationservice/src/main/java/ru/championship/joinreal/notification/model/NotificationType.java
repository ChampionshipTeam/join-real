package ru.championship.joinreal.notification.model;

import java.util.Map;

public enum NotificationType {
    APPROVED_APPLICATION,
    REJECTED_APPLICATION,
    PENDING_APPLICATION,
    OPEN_EVENT,
    CLOSED_EVENT,
    CANCELLED_EVENT,
    SUSPENDED_EVENT;

    private static final Map<String, NotificationType> BY_STATUS = Map.of(
            "OPEN", OPEN_EVENT,
            "CLOSED", CLOSED_EVENT,
            "CANCELLED", CANCELLED_EVENT,
            "SUSPENDED", SUSPENDED_EVENT,
            "APPROVED", APPROVED_APPLICATION,
            "REJECTED", REJECTED_APPLICATION,
            "PENDING", PENDING_APPLICATION
    );

    public static NotificationType fromStatusString(String status) {
        NotificationType result = BY_STATUS.get(status);

        if (result == null) {
            throw new IllegalArgumentException("Unknown status: " + status);
        }

        return result;
    }
}
