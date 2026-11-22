package application.tracking.service;

import application.shared.annotation.ApplicationService;
import application.courier.port.inbound.CourierServicePort;
import application.tracking.instruction.RecordLocationInstruction;
import application.tracking.port.inbound.CourierLocationServicePort;
import application.tracking.port.outbound.CourierLocationPersistencePort;
import domain.courier.entity.Courier;
import domain.shared.valueobject.Distance;
import domain.shared.valueobject.Location;
import domain.tracking.entity.CourierLocation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@ApplicationService
public class CourierLocationApplicationService implements CourierLocationServicePort {

    private final CourierServicePort courierServicePort;
    private final CourierLocationPersistencePort courierLocationPersistencePort;

    public CourierLocationApplicationService(CourierServicePort courierServicePort,
                                             CourierLocationPersistencePort courierLocationPersistencePort) {
        this.courierServicePort = courierServicePort;
        this.courierLocationPersistencePort = courierLocationPersistencePort;
    }

    @Override
    @Transactional(readOnly = true)
    public Distance getTotalTravelDistance(UUID courierId) {
        Courier courier = courierServicePort.getById(courierId);
        return courierLocationPersistencePort.sumTravelDistanceByCourierId(courier.getId());
    }

    @Override
    @Transactional
    public void recordLocation(final RecordLocationInstruction recordLocationInstruction) {
        Courier courier = courierServicePort.getById(recordLocationInstruction.getCourierId());
        Location location = new Location(recordLocationInstruction.getLatitude(),
                recordLocationInstruction.getLongitude());
        CourierLocation previous = courierLocationPersistencePort.findLastByCourierId(courier.getId()).orElse(null);
        CourierLocation courierLocation = CourierLocation.recordLocation(
                courier.getId(), location, recordLocationInstruction.getRecordedAt(), previous, LocalDateTime.now());
        courierLocationPersistencePort.save(courierLocation);
    }
}
