package ru.championship.joinreal.notification.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import ru.championship.joinreal.notification.data.KafkaConstants;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;
import ru.championship.joinreal.notification.dto.SubscriptionMessageDTO;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapAddress;

    @Bean
    public ConsumerFactory<String, ApplicationMessageDTO> applicationFactory() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaConstants.APPLICATION_GROUP_ID);

        JacksonJsonDeserializer<ApplicationMessageDTO> jsonDeserializer =
                new JacksonJsonDeserializer<>(ApplicationMessageDTO.class);

        return new DefaultKafkaConsumerFactory<>(
                properties,
                new StringDeserializer(),
                jsonDeserializer
        );
    }

    @Bean
    public ConsumerFactory<String, EventMessageDTO> eventFactory() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaConstants.EVENT_GROUP_ID);

        JacksonJsonDeserializer<EventMessageDTO> jsonDeserializer =
                new JacksonJsonDeserializer<>(EventMessageDTO.class);

        return new DefaultKafkaConsumerFactory<>(
                properties,
                new StringDeserializer(),
                jsonDeserializer
        );
    }

    @Bean
    public ConsumerFactory<String, SubscriptionMessageDTO> subscriptionFactory() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaConstants.SUBSCRIPTION_GROUP_ID);

        JacksonJsonDeserializer<SubscriptionMessageDTO> jsonDeserializer =
                new JacksonJsonDeserializer<>(SubscriptionMessageDTO.class);

        return new DefaultKafkaConsumerFactory<>(
                properties,
                new StringDeserializer(),
                jsonDeserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ApplicationMessageDTO> applicationContainerFactory (
            ConsumerFactory<String, ApplicationMessageDTO> consumerFactory
    ) {
        var containerFactory = new ConcurrentKafkaListenerContainerFactory<String, ApplicationMessageDTO>();
        containerFactory.setConcurrency(1);
        containerFactory.setConsumerFactory(consumerFactory);

        return containerFactory;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, EventMessageDTO> eventContainerFactory (
            ConsumerFactory<String, EventMessageDTO> consumerFactory
    ) {
        var containerFactory = new ConcurrentKafkaListenerContainerFactory<String, EventMessageDTO>();
        containerFactory.setConcurrency(1);
        containerFactory.setConsumerFactory(consumerFactory);

        return containerFactory;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, SubscriptionMessageDTO> subscriptionContainerFactory (
            ConsumerFactory<String, SubscriptionMessageDTO> consumerFactory
    ) {
        var containerFactory = new ConcurrentKafkaListenerContainerFactory<String, SubscriptionMessageDTO>();
        containerFactory.setConcurrency(1);
        containerFactory.setConsumerFactory(consumerFactory);

        return containerFactory;
    }
 }
