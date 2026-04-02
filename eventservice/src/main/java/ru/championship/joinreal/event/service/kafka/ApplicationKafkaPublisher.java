package ru.championship.joinreal.event.service.kafka;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.championship.joinreal.event.config.ApplicationProducer;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.mapper.kafka.ApplicationMessageMapper;

@Component
@AllArgsConstructor
public class ApplicationKafkaPublisher {
    private final ApplicationMessageMapper applicationMessageMapper;
    private final ApplicationProducer applicationProducer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleApplicationCreated(EventCreatedApplication eventCreatedApplication) {
        Application application = eventCreatedApplication.getApplication();

        String key = application.getStatus() + "_" + application.getId();
        ApplicationMessageDTO applicationMessage = applicationMessageMapper.toDto(application,
                eventCreatedApplication.getEventService());

        applicationProducer.send(key, applicationMessage);
    }
}
