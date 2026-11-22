package application.store.port.outbound;

import domain.courier.valueobject.CourierId;
import domain.store.entity.StoreEntry;
import domain.store.valueobject.StoreId;

import java.time.LocalDateTime;
import java.util.Optional;

public interface StoreEntryPersistencePort {
    Optional<LocalDateTime> findLastEntryTime(CourierId courierId, StoreId storeId);

    void save(StoreEntry storeEntry);
}
