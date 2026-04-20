package ru.championship.joinreal.event.mapper;

import org.mapstruct.Mapper;
import ru.championship.joinreal.event.dto.creatorsub.MyCreatorSubscriptionInfoDTO;
import ru.championship.joinreal.event.dto.creatorsub.SubscriberInfoDTO;
import ru.championship.joinreal.event.entity.CreatorSubscription;

@Mapper(componentModel = "spring")
public interface CreatorSubscriptionMapper {

    MyCreatorSubscriptionInfoDTO toMySubscriptionDTO(CreatorSubscription subscription);

    @org.mapstruct.Mapping(target = "userId", source = "id.subscriberId")
    @org.mapstruct.Mapping(target = "source", constant = "INTERNAL")
    SubscriberInfoDTO toSubscriberDTO(CreatorSubscription subscription);
}