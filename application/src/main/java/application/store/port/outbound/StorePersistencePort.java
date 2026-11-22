package application.store.port.outbound;

import domain.shared.valueobject.BoundingBox;
import domain.store.entity.Store;
import domain.store.valueobject.StoreId;

import java.util.List;
import java.util.Optional;

public interface StorePersistencePort {
    List<Store> findAll();

    Optional<Store> findById(StoreId storeId);

    Store save(Store store);

    void deleteById(StoreId storeId);

    List<Store> findStoresWithinBoundingBox(BoundingBox box);
}
