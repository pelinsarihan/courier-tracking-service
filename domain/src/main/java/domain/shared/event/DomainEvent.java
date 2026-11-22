package domain.shared.event;

import domain.shared.exception.DomainException;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static domain.shared.exception.constant.DomainErrorEnum.DOMAIN_EVENT_OCCURRED_ON_REQUIRED_ERROR;

public abstract class DomainEvent {

    private final UUID eventId;
    private final LocalDateTime eventDate;

    protected DomainEvent(LocalDateTime occurredOn) {
        if (Objects.isNull(occurredOn)) {
            throw new DomainException(DOMAIN_EVENT_OCCURRED_ON_REQUIRED_ERROR);
        }
        this.eventId = UUID.randomUUID();
        this.eventDate = occurredOn;
    }

    public UUID eventId() {
        return eventId;
    }

    public LocalDateTime eventDate() {
        return eventDate;
    }

    public int eventVersion() {
        return 1;
    }
}
