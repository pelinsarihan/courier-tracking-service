package infrastructure.adapter.store.outbound.persistence;

import application.store.port.outbound.StoreEntryPersistencePort;
import domain.courier.valueobject.CourierId;
import domain.store.entity.StoreEntry;
import domain.store.valueobject.StoreId;
import infrastructure.adapter.store.outbound.persistence.entity.StoreEntryJpaEntity;
import infrastructure.adapter.store.outbound.persistence.repository.StoreEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StoreEntryPersistenceAdapter implements StoreEntryPersistencePort {

    private final StoreEntryRepository storeEntryRepository;

    @Override
    public Optional<LocalDateTime> findLastEntryTime(CourierId courierId, StoreId storeId) {
        return storeEntryRepository.findLastEntryTime(courierId.getValue(), storeId.getValue());
    }

    @Override
    public void save(StoreEntry storeEntry) {
        storeEntryRepository.save(StoreEntryJpaEntity.builder()
                .courierId(storeEntry.getCourierId().getValue())
                .storeId(storeEntry.getStoreId().getValue())
                .entryTime(storeEntry.getEntryTime())
                .build());
    }
}
