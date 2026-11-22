package infrastructure.message.publisher;

import domain.shared.event.DomainEvent;

public interface EventPublisher {

    void publish(DomainEvent event);
}
