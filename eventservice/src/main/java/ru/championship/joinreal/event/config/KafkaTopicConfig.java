package ru.championship.joinreal.event.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import ru.championship.joinreal.event.data.KafkaConstants;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic applicationTopic() {
        return TopicBuilder.name(KafkaConstants.APPLICATION_TOPIC_NAME).build();
    }

    @Bean NewTopic eventTopic() {
        return TopicBuilder.name(KafkaConstants.EVENT_TOPIC_NAME).build();
    }

    @Bean NewTopic subscriptionTopic() {
        return TopicBuilder.name(KafkaConstants.SUBSCRIPTION_TOPIC_NAME).build();
    }
}
