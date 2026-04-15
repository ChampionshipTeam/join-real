package ru.championship.joinreal.event.service.kafka;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.championship.joinreal.event.config.ApplicationProducer;

@Component
@AllArgsConstructor
public class ApplicationKafkaPublisher {
    private final ApplicationProducer applicationProducer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleApplicationCreated(EventCreatedApplication eventCreatedApplication) {
        String key = eventCreatedApplication.getApplicationStatus() + "_" + eventCreatedApplication.getApplicationId();

        applicationProducer.send(key, eventCreatedApplication.getApplicationMessage());
    }
}
