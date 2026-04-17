package ru.championship.joinreal.event.service.kafka;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.championship.joinreal.event.config.EventProducer;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.mapper.kafka.EventMessageMapper;

@Component
@AllArgsConstructor
public class EventKafkaPublisher {
    private final EventMessageMapper eventMessageMapper;
    private final EventProducer eventProducer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEventCreated(EventCreatedEvent eventCreatedEvent) {
        Event event = eventCreatedEvent.getEvent();
        Long subscriberId = eventCreatedEvent.getSubscriberId();

        String key = event.getStatus() + "_" + event.getId();
        EventMessageDTO eventMessage = eventMessageMapper.toDto(event, subscriberId);

        eventProducer.send(key, eventMessage);
    }
}
