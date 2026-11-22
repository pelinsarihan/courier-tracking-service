package application.tracking.port.outbound;

import domain.courier.valueobject.CourierId;
import domain.shared.valueobject.Distance;
import domain.tracking.entity.CourierLocation;

import java.util.Optional;

public interface CourierLocationPersistencePort {

    CourierLocation save(CourierLocation courierLocation);

    Optional<CourierLocation> findLastByCourierId(CourierId courierId);

    Distance sumTravelDistanceByCourierId(CourierId courierId);
}
