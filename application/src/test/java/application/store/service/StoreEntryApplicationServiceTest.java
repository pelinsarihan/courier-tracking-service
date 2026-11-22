package application.store.service;

import application.support.InMemoryStoreEntryPersistencePort;
import application.support.InMemoryStorePersistencePort;
import domain.courier.valueobject.CourierId;
import domain.shared.valueobject.Location;
import domain.store.entity.Store;
import domain.store.entity.StoreEntry;
import domain.store.service.StoreEntryDomainService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class StoreEntryApplicationServiceTest {

    private final InMemoryStoreEntryPersistencePort storeEntryPersistencePort =
            new InMemoryStoreEntryPersistencePort();
    private final InMemoryStorePersistencePort storePersistencePort = new InMemoryStorePersistencePort();
    private final StoreEntryDomainService storeEntryDomainService = new StoreEntryDomainService();
    private final StoreEntryApplicationService storeEntryApplicationService =
            new StoreEntryApplicationService(storeEntryPersistencePort, storeEntryDomainService, storePersistencePort);

    private Store seedStore(double latitude, double longitude) {
        Store store = Store.create("Atasehir", new Location(latitude, longitude));
        storePersistencePort.save(store);
        return store;
    }

    @Test
    void logStoreEntry_Should_LogStoreEntry_When_CourierIsInsideStore() {
        // given
        seedStore(40.99, 29.12);
        UUID courierId = UUID.randomUUID();
        LocalDateTime recordedAt = LocalDateTime.now();

        // when
        storeEntryApplicationService.logStoreEntry(courierId, 40.99, 29.12, recordedAt);

        // then
        assertThat(storeEntryPersistencePort.size()).isEqualTo(1);
    }

    @Test
    void logStoreEntry_Should_NotLogStoreEntry_When_CourierIsOutsideAnyStore() {
        // given
        seedStore(40.99, 29.12);
        UUID courierId = UUID.randomUUID();
        LocalDateTime recordedAt = LocalDateTime.now();

        // when
        storeEntryApplicationService.logStoreEntry(courierId, 0.0, 0.0, recordedAt);

        // then
        assertThat(storeEntryPersistencePort.size()).isZero();
    }

    @Test
    void logStoreEntry_Should_NotLogStoreEntry_When_WithinReentryWindow() {
        // given
        Store store = seedStore(40.99, 29.12);
        UUID courierId = UUID.randomUUID();
        LocalDateTime recordedAt = LocalDateTime.now();
        storeEntryPersistencePort.save(StoreEntry.create(new CourierId(courierId), store.getId(), recordedAt));

        // when
        storeEntryApplicationService.logStoreEntry(courierId, 40.99, 29.12, recordedAt);

        // then
        assertThat(storeEntryPersistencePort.size()).isEqualTo(1);
    }
}
