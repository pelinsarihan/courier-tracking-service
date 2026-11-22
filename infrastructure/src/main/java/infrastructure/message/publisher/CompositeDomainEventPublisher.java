package infrastructure.message.publisher;

import domain.shared.event.DomainEvent;
import domain.shared.publisher.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class CompositeDomainEventPublisher implements DomainEventPublisher<DomainEvent> {

    private final List<EventPublisher> publishers;

    @Override
    public void publish(DomainEvent event) {
        if (Objects.isNull(event)) {
            return;
        }
        publishers.forEach(channel -> channel.publish(event));
    }

    @Override
    public void publishAll(Collection<DomainEvent> events) {
        if (Objects.isNull(events)) {
            return;
        }
        events.forEach(this::publish);
    }
}
