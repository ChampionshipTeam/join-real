package ru.championship.joinreal.event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.creatorsub.CreatorSubscriptionDTO;
import ru.championship.joinreal.event.dto.creatorsub.SubscriberDTO;
import ru.championship.joinreal.event.entity.CreatorSubscription;

@Mapper(componentModel = "spring")
public interface CreatorSubscriptionMapper {

    @Mapping(source = "creatorId", target = "creatorId")
    CreatorSubscriptionDTO toSubscriptionDTO(CreatorSubscription subscription);

    @Mapping(source = "subscriberId", target = "subscriberId")
    SubscriberDTO toSubscriberDTO(CreatorSubscription subscription);
}