package ru.championship.joinreal.event.config;

import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;

@Component
@AllArgsConstructor
public class EventProducer {
    private final KafkaTemplate<String, EventMessageDTO> kafkaTemplate;

    public void send(EventMessageDTO eventMessage) {
        kafkaTemplate.send("event-topic", eventMessage.getId(), eventMessage);
    }
}
