package infrastructure.message.publisher;

import domain.shared.event.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SpringEventPublishingAdapter implements EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringEventPublishingAdapter(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(DomainEvent event) {
        log.info("Publishing domain event type={} eventId={} eventDate={}",
                event.getClass().getSimpleName(), event.eventId(), event.eventDate());
        applicationEventPublisher.publishEvent(event);
    }
}
