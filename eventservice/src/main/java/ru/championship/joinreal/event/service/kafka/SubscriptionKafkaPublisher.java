package ru.championship.joinreal.event.service.kafka;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.championship.joinreal.event.config.SubscriptionProducer;
import ru.championship.joinreal.event.dto.kafka.SubscriptionMessageDTO;
import ru.championship.joinreal.event.mapper.kafka.SubscriptionMessageMapper;

@Component
@AllArgsConstructor
public class SubscriptionKafkaPublisher {
    private final SubscriptionProducer subscriptionProducer;
    private final SubscriptionMessageMapper subscriptionMessageMapper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleSubscriptionCreated(EventCreatedSubscription eventCreatedSubscription) {
        SubscriptionMessageDTO subscriptionMessage = subscriptionMessageMapper.toDTO(
                eventCreatedSubscription.getCreatorSubscription()
        );

        String key = "SUBSCRIBED_" + subscriptionMessage.getCreatorId() + subscriptionMessage.getSubscriberId();

        subscriptionProducer.send(key, subscriptionMessage);
    }
}
