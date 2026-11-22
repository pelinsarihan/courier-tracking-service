package domain.tracking.entity;

import domain.courier.valueobject.CourierId;
import domain.shared.event.DomainEvent;
import domain.shared.exception.DomainException;
import domain.shared.valueobject.Distance;
import domain.shared.valueobject.Location;
import domain.tracking.event.CourierLocationRecordedEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class CourierLocationTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 12, 0, 0);
    private static final LocalDateTime EARLIER = LocalDateTime.of(2026, 1, 1, 11, 0, 0);

    private final CourierId courierId = new CourierId(UUID.randomUUID());
    private final Location location = new Location(40.99, 29.12);

    @Test
    void recordLocation_Should_SetZeroDistance_When_NoPreviousReading() {
        // given
        LocalDateTime recordedAt = EARLIER;

        // when
        CourierLocation reading = CourierLocation.recordLocation(courierId, location, recordedAt, null, NOW);

        // then
        assertThat(reading.getTravelDistance()).isEqualTo(Distance.ZERO);
        assertThat(reading.getTravelDistance().kilometers()).isEqualTo(0.0);

        List<DomainEvent> events = reading.pullDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(CourierLocationRecordedEvent.class);
        CourierLocationRecordedEvent event = (CourierLocationRecordedEvent) events.get(0);
        assertThat(event.courierId()).isEqualTo(courierId.getValue());
        assertThat(event.latitude()).isEqualTo(location.latitude());
        assertThat(event.longitude()).isEqualTo(location.longitude());
        assertThat(event.recordedAt()).isEqualTo(recordedAt);
    }

    @Test
    void recordLocation_Should_ComputeSegmentDistance_When_PreviousReadingExists() {
        // given
        CourierLocation previous = CourierLocation.recordLocation(courierId, location, EARLIER, null, NOW);
        Location newLocation = new Location(41.00, 29.13);
        double expected = previous.getLocation().calculateDistance(newLocation);

        // when
        CourierLocation reading = CourierLocation.recordLocation(courierId, newLocation, NOW, previous, NOW);

        // then
        assertThat(reading.getTravelDistance().kilometers()).isGreaterThan(0.0);
        assertThat(reading.getTravelDistance().kilometers()).isCloseTo(expected, within(1e-9));
    }

    @Test
    void recordLocation_Should_RejectReading_When_RecordedAtIsInFuture() {
        // given
        LocalDateTime recordedAt = NOW.plusSeconds(1);

        // when / then
        assertThatThrownBy(() -> CourierLocation.recordLocation(courierId, location, recordedAt, null, NOW))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1106));
    }

    @Test
    void recordLocation_Should_RejectReading_When_RecordedAtIsNotAfterPrevious() {
        // given
        CourierLocation previous = CourierLocation.recordLocation(courierId, location, EARLIER, null, NOW);
        LocalDateTime recordedAt = EARLIER; // equal to previous.recordedAt

        // when / then
        assertThatThrownBy(() -> CourierLocation.recordLocation(courierId, location, recordedAt, previous, NOW))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1107));
    }

    @Test
    void recordLocation_Should_RejectReading_When_CourierIdIsNull() {
        // when / then
        assertThatThrownBy(() -> CourierLocation.recordLocation(null, location, EARLIER, null, NOW))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1104));
    }

    @Test
    void recordLocation_Should_RejectReading_When_LocationIsNull() {
        // when / then
        assertThatThrownBy(() -> CourierLocation.recordLocation(courierId, null, EARLIER, null, NOW))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1103));
    }

    @Test
    void recordLocation_Should_RejectReading_When_RecordedAtIsNull() {
        // when / then
        assertThatThrownBy(() -> CourierLocation.recordLocation(courierId, location, null, null, NOW))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1101));
    }

    @Test
    void recordLocation_Should_RejectReading_When_NowIsNull() {
        // when / then
        assertThatThrownBy(() -> CourierLocation.recordLocation(courierId, location, EARLIER, null, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1105));
    }
}
