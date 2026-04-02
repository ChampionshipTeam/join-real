package ru.championship.joinreal.notification.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;

import java.util.Arrays;

@Service
@AllArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final NotificationService notificationService;
    private final String applicationMessageTopicName = "application-topic";
    private final String eventMessageTopicName = "event-topic";
    private final String applicationContainerFactoryName = "applicationContainerFactory";
    private final String eventContainerFactoryName = "eventContainerFactory";


    @KafkaListener(topics = applicationMessageTopicName, containerFactory = applicationContainerFactoryName)
    @RetryableTopic(
            backOff = @BackOff(delay = 1000, multiplier = 2.0)
    )
    public void consumeApplications(ConsumerRecord<String, ApplicationMessageDTO> applicationMessage) {

        try {
        notificationService.handleApplicationType(applicationMessage.key(), applicationMessage.value());
        } catch (Exception e) {
            log.error("Couldn't consume message from application topic, because: {}",
                    Arrays.toString(e.getStackTrace()));
            throw e;
        }
    }

    @KafkaListener(topics = eventMessageTopicName, containerFactory = eventContainerFactoryName)
    @RetryableTopic(
            backOff = @BackOff(delay = 1000, multiplier = 2.0)
    )
    public void consumeEvents(ConsumerRecord<String, EventMessageDTO> eventMessage) {
        try {
            notificationService.handleEventType(eventMessage.key(), eventMessage.value());
        } catch (Exception e) {
            log.error("Couldn't consume message from event topic, because: {}",
                    Arrays.toString(e.getStackTrace()));
            throw e;
        }
    }
}
