package domain.tracking.event;

import domain.shared.event.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;

public final class CourierLocationRecordedEvent extends DomainEvent {

    private final UUID courierId;
    private final double latitude;
    private final double longitude;
    private final LocalDateTime recordedAt;

    public CourierLocationRecordedEvent(UUID courierId, double latitude, double longitude,
                                        LocalDateTime recordedAt, LocalDateTime occurredOn) {
        super(occurredOn);
        this.courierId = courierId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recordedAt = recordedAt;
    }

    public UUID courierId() {
        return courierId;
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    public LocalDateTime recordedAt() {
        return recordedAt;
    }
}
