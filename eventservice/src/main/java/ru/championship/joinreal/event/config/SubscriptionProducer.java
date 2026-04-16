package ru.championship.joinreal.event.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.data.KafkaConstants;
import ru.championship.joinreal.event.dto.kafka.SubscriptionMessageDTO;

@Component
@AllArgsConstructor
@Slf4j
public class SubscriptionProducer {
    private final KafkaTemplate<String, SubscriptionMessageDTO> kafkaTemplate;

    public void send(String key, SubscriptionMessageDTO subscriptionMessage) {
        kafkaTemplate.send(KafkaConstants.SUBSCRIPTION_TOPIC_NAME, key, subscriptionMessage).whenComplete(
                (result, exception) ->
                {
                    if (exception != null) {
                        log.error("Couldn't send message to {} because: ", result.getProducerRecord().topic(),
                                exception);
                    } else {
                        log.info("Message with id: {} sent to topic {} offset {}",
                                result.getProducerRecord().key(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
