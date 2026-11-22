package domain.store.service;

import domain.courier.valueobject.CourierId;
import domain.shared.annotation.DomainService;
import domain.shared.exception.DomainException;
import domain.shared.valueobject.Location;
import domain.store.entity.Store;
import domain.store.entity.StoreEntry;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import static domain.shared.exception.constant.DomainErrorEnum.STORE_ENTRY_DETECTION_ARGUMENTS_REQUIRED_ERROR;

@DomainService
public class StoreEntryDomainService {

    public Optional<StoreEntry> logStoreEntry(
            CourierId courierId,
            Store store,
            Location currentLocation,
            LocalDateTime recordedAt,
            LocalDateTime lastEntryTime) {
        if (Objects.isNull(courierId) || Objects.isNull(store)
                || Objects.isNull(currentLocation) || Objects.isNull(recordedAt)) {
            throw new DomainException(STORE_ENTRY_DETECTION_ARGUMENTS_REQUIRED_ERROR);
        }
        if (!store.isCourierInside(currentLocation)) {
            return Optional.empty();
        }
        if (StoreEntry.isWithinReentryWindow(lastEntryTime, recordedAt)) {
            return Optional.empty();
        }
        return Optional.of(StoreEntry.create(courierId, store.getId(), recordedAt));
    }
}
