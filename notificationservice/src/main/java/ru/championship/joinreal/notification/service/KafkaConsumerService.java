package ru.championship.joinreal.notification.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.data.KafkaConstants;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;
import ru.championship.joinreal.notification.dto.SubscriptionMessageDTO;

@Service
@AllArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final NotificationService notificationService;

    @KafkaListener(topics = KafkaConstants.APPLICATION_TOPIC_NAME,
                   containerFactory = KafkaConstants.APPLICATION_CONTAINER_FACTORY_NAME)
    @RetryableTopic(
            attempts = KafkaConstants.NUMBER_ATTEMPTS_FOR_RETRY,
            dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR,
            backOff = @BackOff(delay = KafkaConstants.VALUE_DELAY_FOR_BACKOFF,
                               multiplier = KafkaConstants.VALUE_MULTIPLIER_FOR_BACKOFF)
    )
    public void consumeApplications(ConsumerRecord<String, ApplicationMessageDTO> applicationMessage) {
        try {
        notificationService.handleApplicationType(applicationMessage.key(), applicationMessage.value());
        } catch (Exception e) {
            log.error("Couldn't consume message from application topic, because: ", e);
            throw e;
        }
    }

    @KafkaListener(topics = KafkaConstants.EVENT_TOPIC_NAME,
                   containerFactory = KafkaConstants.EVENT_CONTAINER_FACTORY_NAME)
    @RetryableTopic(
            attempts = KafkaConstants.NUMBER_ATTEMPTS_FOR_RETRY,
            dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR,
            backOff = @BackOff(delay = KafkaConstants.VALUE_DELAY_FOR_BACKOFF,
                               multiplier = KafkaConstants.VALUE_MULTIPLIER_FOR_BACKOFF)
    )
    public void consumeEvents(ConsumerRecord<String, EventMessageDTO> eventMessage) {
        try {
            notificationService.handleEventType(eventMessage.key(), eventMessage.value());
        } catch (Exception e) {
            log.error("Couldn't consume message from event topic, because: ", e);
            throw e;
        }
    }

    @KafkaListener(topics = KafkaConstants.SUBSCRIPTION_TOPIC_NAME,
            containerFactory = KafkaConstants.SUBSCRIPTION_CONTAINER_FACTORY_NAME)
    @RetryableTopic(
            attempts = KafkaConstants.NUMBER_ATTEMPTS_FOR_RETRY,
            dltStrategy = DltStrategy.ALWAYS_RETRY_ON_ERROR,
            backOff = @BackOff(delay = KafkaConstants.VALUE_DELAY_FOR_BACKOFF,
                    multiplier = KafkaConstants.VALUE_MULTIPLIER_FOR_BACKOFF)
    )
    public void consumeSubscriptions(ConsumerRecord<String, SubscriptionMessageDTO> subscriptionMessage) {
        try {
            notificationService.handleSubscription(subscriptionMessage.key(), subscriptionMessage.value());
        } catch (Exception e) {
            log.error("Couldn't consume message from subscription topic, because: ", e);
            throw e;
        }
    }
}
