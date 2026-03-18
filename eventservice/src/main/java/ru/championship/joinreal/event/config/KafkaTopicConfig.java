package ru.championship.joinreal.event.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic applicationTopic() {
        return TopicBuilder.name("application-topic").partitions(2).build();
    }

    @Bean NewTopic eventTopic() {
        return TopicBuilder.name("event-topic").partitions(3).build();
    }
}
