package ru.championship.joinreal.event.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;

import java.util.Arrays;

@Component
@AllArgsConstructor
@Slf4j
public class EventProducer {
    private final KafkaTemplate<String, EventMessageDTO> kafkaTemplate;
    private final String eventMessageTopicName = "event-topic";

    public void send(String key, EventMessageDTO eventMessage) {
        try {
            kafkaTemplate.send(eventMessageTopicName, key, eventMessage);
        } catch (Exception e) {
            log.error("Couldn't send message to event topic because: {}", Arrays.toString(e.getStackTrace()));
        }
    }
}
