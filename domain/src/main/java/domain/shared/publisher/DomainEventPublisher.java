package domain.shared.publisher;

import domain.shared.event.DomainEvent;

import java.util.Collection;

public interface DomainEventPublisher<T extends DomainEvent> {

    void publish(T event);

    void publishAll(Collection<T> events);
}
