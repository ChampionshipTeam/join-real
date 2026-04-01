package ru.championship.joinreal.event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.creatorsub.CreatorSubscriptionInfoDTO;
import ru.championship.joinreal.event.entity.CreatorSubscription;

@Mapper(componentModel = "spring")
public interface CreatorSubscriptionMapper {

    @Mapping(target = "userId", source = "creatorId")
    CreatorSubscriptionInfoDTO toMySubscriptionDTO(CreatorSubscription subscription);

    @Mapping(target = "userId", source = "subscriberId")
    CreatorSubscriptionInfoDTO toSubscriberDTO(CreatorSubscription subscription);
}