package application.store.service;

import application.shared.annotation.ApplicationService;
import application.store.port.inbound.StoreEntryServicePort;
import application.store.port.outbound.StoreEntryPersistencePort;
import application.store.port.outbound.StorePersistencePort;
import domain.courier.valueobject.CourierId;
import domain.shared.valueobject.BoundingBox;
import domain.shared.valueobject.Location;
import domain.store.entity.Store;
import domain.store.service.StoreEntryDomainService;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationService
public class StoreEntryApplicationService implements StoreEntryServicePort {

    private final StoreEntryPersistencePort storeEntryPersistencePort;
    private final StoreEntryDomainService storeEntryDomainService;
    private final StorePersistencePort storePersistencePort;

    public StoreEntryApplicationService(StoreEntryPersistencePort storeEntryPersistencePort,
                                        StoreEntryDomainService storeEntryDomainService,
                                        StorePersistencePort storePersistencePort) {
        this.storeEntryPersistencePort = storeEntryPersistencePort;
        this.storeEntryDomainService = storeEntryDomainService;
        this.storePersistencePort = storePersistencePort;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logStoreEntry(UUID courierId, double latitude, double longitude, LocalDateTime recordedAt) {
        CourierId cid = new CourierId(courierId);
        Location currentLocation = new Location(latitude, longitude);

        BoundingBox box = new BoundingBox(currentLocation, Store.ENTRY_RADIUS_KM);
        List<Store> candidateStores = storePersistencePort.findStoresWithinBoundingBox(box);

        for (Store store : candidateStores) {
            LocalDateTime lastEntryTime = storeEntryPersistencePort
                    .findLastEntryTime(cid, store.getId())
                    .orElse(null);
            storeEntryDomainService.logStoreEntry(cid, store, currentLocation, recordedAt, lastEntryTime)
                    .ifPresent(storeEntryPersistencePort::save);
        }
    }
}
