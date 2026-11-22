package application.courier.port.outbound;

import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;

import java.util.Optional;

public interface CourierPersistencePort {
    Optional<Courier> findById(CourierId courierId);

    Courier save(Courier courier);
}

