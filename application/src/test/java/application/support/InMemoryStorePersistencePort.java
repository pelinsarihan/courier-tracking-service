package application.support;

import application.store.port.outbound.StorePersistencePort;
import domain.shared.valueobject.BoundingBox;
import domain.store.entity.Store;
import domain.store.valueobject.StoreId;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class InMemoryStorePersistencePort implements StorePersistencePort {

    private final Map<UUID, Store> data = new LinkedHashMap<>();

    @Override
    public List<Store> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Optional<Store> findById(StoreId storeId) {
        return Optional.ofNullable(data.get(storeId.getValue()));
    }

    @Override
    public Store save(Store store) {
        data.put(store.getId().getValue(), store);
        return store;
    }

    @Override
    public void deleteById(StoreId storeId) {
        data.remove(storeId.getValue());
    }

    @Override
    public List<Store> findStoresWithinBoundingBox(BoundingBox box) {
        return data.values().stream()
                .filter(store -> {
                    double latitude = store.getLocation().latitude();
                    double longitude = store.getLocation().longitude();
                    return latitude >= box.minLat() && latitude <= box.maxLat()
                            && longitude >= box.minLng() && longitude <= box.maxLng();
                })
                .collect(Collectors.toList());
    }
}
