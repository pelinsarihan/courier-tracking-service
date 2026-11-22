package domain.tracking.event;

import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierLocationRecordedEventTest {

    private static final LocalDateTime RECORDED_AT = LocalDateTime.of(2026, 1, 1, 11, 0, 0);
    private static final LocalDateTime OCCURRED_ON = LocalDateTime.of(2026, 1, 1, 12, 0, 0);

    @Test
    void constructor_Should_ExposeInputsAndMetadata_When_Constructed() {
        // given
        UUID courierId = UUID.randomUUID();
        double latitude = 40.99;
        double longitude = 29.12;

        // when
        CourierLocationRecordedEvent event =
                new CourierLocationRecordedEvent(courierId, latitude, longitude, RECORDED_AT, OCCURRED_ON);

        // then
        assertThat(event.courierId()).isEqualTo(courierId);
        assertThat(event.latitude()).isEqualTo(latitude);
        assertThat(event.longitude()).isEqualTo(longitude);
        assertThat(event.recordedAt()).isEqualTo(RECORDED_AT);
        assertThat(event.eventId()).isNotNull();
        assertThat(event.eventDate()).isEqualTo(OCCURRED_ON);
        assertThat(event.eventVersion()).isEqualTo(1);
    }

    @Test
    void constructor_Should_RejectEvent_When_OccurredOnIsNull() {
        // given
        UUID courierId = UUID.randomUUID();

        // when / then
        assertThatThrownBy(() -> new CourierLocationRecordedEvent(courierId, 40.99, 29.12, RECORDED_AT, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1902));
    }
}
