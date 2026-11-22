package application.support;

import application.courier.port.outbound.CourierPersistencePort;
import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryCourierPersistencePort implements CourierPersistencePort {

    private final Map<UUID, Courier> store = new HashMap<>();

    @Override
    public Optional<Courier> findById(CourierId courierId) {
        return Optional.ofNullable(store.get(courierId.getValue()));
    }

    @Override
    public Courier save(Courier courier) {
        store.put(courier.getId().getValue(), courier);
        return courier;
    }
}
