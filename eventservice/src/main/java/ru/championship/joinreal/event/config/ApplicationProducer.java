package ru.championship.joinreal.event.config;

import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;

@Component
@AllArgsConstructor
public class ApplicationProducer {
    private final KafkaTemplate<String, ApplicationMessageDTO> kafkaTemplate;

    public void send(ApplicationMessageDTO applicationMessage) {
        kafkaTemplate.send("application-topic", applicationMessage.getId(), applicationMessage);
    }
}
