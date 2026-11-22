package infrastructure.adapter.store.outbound.persistence.repository;

import infrastructure.adapter.store.outbound.persistence.entity.StoreEntryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface StoreEntryRepository extends JpaRepository<StoreEntryJpaEntity, Long> {

    Optional<StoreEntryJpaEntity> findTopByCourierIdAndStoreIdOrderByEntryTimeDesc(UUID courierId, UUID storeId);

    default Optional<LocalDateTime> findLastEntryTime(UUID courierId, UUID storeId) {
        return findTopByCourierIdAndStoreIdOrderByEntryTimeDesc(courierId, storeId)
                .map(StoreEntryJpaEntity::getEntryTime);
    }
}
