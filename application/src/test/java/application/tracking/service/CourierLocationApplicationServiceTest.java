package application.tracking.service;

import application.shared.exception.ApplicationException;
import application.support.FakeCourierServicePort;
import application.support.InMemoryCourierLocationPersistencePort;
import application.tracking.instruction.RecordLocationInstruction;
import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;
import domain.courier.valueobject.CourierName;
import domain.shared.valueobject.Distance;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierLocationApplicationServiceTest {

    private final FakeCourierServicePort courierServicePort = new FakeCourierServicePort();
    private final InMemoryCourierLocationPersistencePort courierLocationPersistencePort =
            new InMemoryCourierLocationPersistencePort();
    private final CourierLocationApplicationService courierLocationApplicationService =
            new CourierLocationApplicationService(courierServicePort, courierLocationPersistencePort);

    private UUID preloadCourier() {
        Courier courier = Courier.register(new CourierName("CourierFirstName", "CourierLastName"));
        courierServicePort.preload(courier);
        return courier.getId().getValue();
    }

    @Test
    void recordLocation_Should_RecordReading_When_CourierExists() {
        // given
        UUID courierId = preloadCourier();
        LocalDateTime recordedAt = LocalDateTime.now().minusMinutes(5);

        // when
        courierLocationApplicationService.recordLocation(
                new RecordLocationInstruction(courierId, 40.99, 29.12, recordedAt));

        // then
        assertThat(courierLocationPersistencePort.findLastByCourierId(new CourierId(courierId))).isPresent();
    }

    @Test
    void recordLocation_Should_ReturnNotFoundError_When_CourierDoesNotExist() {
        // given
        UUID unknownCourierId = UUID.randomUUID();
        RecordLocationInstruction instruction =
                new RecordLocationInstruction(unknownCourierId, 40.99, 29.12, LocalDateTime.now().minusMinutes(5));

        // when / then
        assertThatThrownBy(() -> courierLocationApplicationService.recordLocation(instruction))
                .isInstanceOfSatisfying(ApplicationException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(2000));
    }

    @Test
    void getTotalTravelDistance_Should_ReturnAccumulatedDistance_When_ReadingsExist() {
        // given
        UUID courierId = preloadCourier();
        LocalDateTime first = LocalDateTime.now().minusMinutes(10);
        LocalDateTime second = LocalDateTime.now().minusMinutes(5);
        courierLocationApplicationService.recordLocation(new RecordLocationInstruction(courierId, 40.99, 29.12, first));
        courierLocationApplicationService.recordLocation(new RecordLocationInstruction(courierId, 41.05, 29.20, second));

        // when
        Distance total = courierLocationApplicationService.getTotalTravelDistance(courierId);

        // then
        assertThat(total.kilometers()).isGreaterThan(0.0);
    }

    @Test
    void getTotalTravelDistance_Should_ReturnZero_When_NoReadingsExist() {
        // given
        UUID courierId = preloadCourier();

        // when
        Distance total = courierLocationApplicationService.getTotalTravelDistance(courierId);

        // then
        assertThat(total.kilometers()).isEqualTo(0.0);
    }
}
