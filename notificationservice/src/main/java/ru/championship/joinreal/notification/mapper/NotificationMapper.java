package ru.championship.joinreal.notification.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.championship.joinreal.notification.dto.NotificationResponse;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.model.NotificationData;

import java.util.HashMap;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(source = "notificationData", target = "data", qualifiedByName = "toDataMap")
    NotificationResponse toResponse(Notification notification);

    @Named("toDataMap")
    default Map<String, String> toDataMap(NotificationData data) {
        if (data == null) {
            return new HashMap<>();
        }

        Map<String, String> dataMap = new HashMap<>();

        if (data.getEventId() != null) {
            dataMap.put("event_id", String.valueOf(data.getEventId()));
        }

        if (data.getEventName() != null) {
            dataMap.put("event_name", data.getEventName());
        }

        if (data.getRelatedUserId() != null) {
            dataMap.put("related_user_id", String.valueOf(data.getRelatedUserId()));
        }

        if (data.getComment() != null) {
            dataMap.put("comment", data.getComment());
        }

        return dataMap;
    }
}
