package ru.championship.joinreal.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;

@Service
@Slf4j
public class KafkaDLTConsumerService {

    private final String dltConsumerGroupName = "dlt-group";
    private final String dltApplicationTopicName = "application-topic-dlt";
    private final String dltEventTopicName = "event-topic-dlt";
    private final String applicationContainerFactoryName = "applicationContainerFactory";
    private final String eventContainerFactoryName = "eventContainerFactory";

    @KafkaListener(topics = dltApplicationTopicName, groupId = dltConsumerGroupName,
            containerFactory = applicationContainerFactoryName)
    public void consumeDLTApplications(ConsumerRecord<String, ApplicationMessageDTO> applicationMessageRecord) {
        log.error("Application message in DLT: key={}, value={}", applicationMessageRecord.key(),
                applicationMessageRecord.value());
    }

    @KafkaListener(topics = dltEventTopicName, groupId = dltConsumerGroupName,
            containerFactory = eventContainerFactoryName)
    public void consumeDLTEvents(ConsumerRecord<String, EventMessageDTO> eventMessageRecord) {
        log.error("Event message in DLT: key={}, value={}", eventMessageRecord.key(),
                eventMessageRecord.value());
    }
}
