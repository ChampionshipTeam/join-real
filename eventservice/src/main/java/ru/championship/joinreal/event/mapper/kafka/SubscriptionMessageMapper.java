package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.kafka.SubscriptionMessageDTO;
import ru.championship.joinreal.event.entity.CreatorSubscription;

import java.time.ZoneOffset;

@Mapper(componentModel = "spring", imports = ZoneOffset.class)
public interface SubscriptionMessageMapper {

    @Mapping(target = "creatorId", expression = "java(creatorSubscription.getId().getCreatorId())")
    @Mapping(target = "subscriberId", expression = "java(creatorSubscription.getId().getSubscriberId())")
    @Mapping(target = "createdAt", expression = "java(creatorSubscription.getCreatedAt().atOffset(ZoneOffset.UTC))")
    SubscriptionMessageDTO toDTO(CreatorSubscription creatorSubscription);
}
