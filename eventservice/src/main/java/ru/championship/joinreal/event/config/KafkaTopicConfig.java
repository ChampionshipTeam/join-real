package ru.championship.joinreal.event.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import ru.championship.joinreal.event.data.KafkaData;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic applicationTopic() {
        return TopicBuilder.name(KafkaData.APPLICATION_TOPIC_NAME).build();
    }

    @Bean NewTopic eventTopic() {
        return TopicBuilder.name(KafkaData.EVENT_TOPIC_NAME).build();
    }
}
