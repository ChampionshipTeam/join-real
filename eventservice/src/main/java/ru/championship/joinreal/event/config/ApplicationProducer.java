package ru.championship.joinreal.event.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;

import java.util.Arrays;

@Component
@AllArgsConstructor
@Slf4j
public class ApplicationProducer {
    private final KafkaTemplate<String, ApplicationMessageDTO> kafkaTemplate;
    private final String applicationMessageTopicName = "application-topic";

    public void send(String key, ApplicationMessageDTO applicationMessage) {
        try {
            kafkaTemplate.send(applicationMessageTopicName, key, applicationMessage);
        } catch (Exception e) {
            log.error("Couldn't send message to application topic because: {}", Arrays.toString(e.getStackTrace()));
        }
    }
}
