package ru.championship.joinreal.notification.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;

@Service
@AllArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final NotificationService notificationService;

    @KafkaListener(topics = "application-topic", containerFactory = "applicationContainerFactory")
    public void consumeApplications(ConsumerRecord<String, ApplicationMessageDTO> application,
                                    Acknowledgment acknowledgment) {
        try {
            notificationService.handleApplicationType(application.key(), application.value());
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @KafkaListener(topics = "event-topic", containerFactory = "eventContainerFactory")
    public void consumeEvents(ConsumerRecord<String, EventMessageDTO> event, Acknowledgment acknowledgment) {
        try {
            notificationService.handleEventType(event.key(), event.value());
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}
