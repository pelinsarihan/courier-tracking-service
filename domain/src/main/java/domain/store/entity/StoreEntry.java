package domain.store.entity;

import domain.courier.valueobject.CourierId;
import domain.shared.entity.BaseEntity;
import domain.shared.exception.DomainException;
import domain.store.valueobject.StoreEntryId;
import domain.store.valueobject.StoreId;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static domain.shared.exception.constant.DomainErrorEnum.STORE_ENTRY_COURIER_ID_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_ENTRY_TIME_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_ENTRY_ID_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_ENTRY_NOW_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_ENTRY_STORE_ID_REQUIRED_ERROR;

public class StoreEntry extends BaseEntity<StoreEntryId> {

    private static final long RE_ENTRY_THRESHOLD_MINUTES = 1;

    private final CourierId courierId;
    private final StoreId storeId;
    private final LocalDateTime entryTime;

    private StoreEntry(Builder builder) {
        super(requireId(builder.storeEntryId));
        validateCourierId(builder.courierId);
        validateStoreId(builder.storeId);
        validateEntryTime(builder.entryTime);

        this.courierId = builder.courierId;
        this.storeId = builder.storeId;
        this.entryTime = builder.entryTime;
    }

    public static StoreEntry create(CourierId courierId, StoreId storeId, LocalDateTime entryTime) {
        validateCourierId(courierId);
        validateStoreId(storeId);
        validateEntryTime(entryTime);
        return StoreEntry.builder()
                .storeEntryId(new StoreEntryId(UUID.randomUUID()))
                .courierId(courierId)
                .storeId(storeId)
                .entryTime(entryTime)
                .build();
    }

    public static boolean isWithinReentryWindow(LocalDateTime lastEntryTime, LocalDateTime now) {
        validateNow(now);
        if (Objects.isNull(lastEntryTime)) {
            return false;
        }
        return now.isBefore(lastEntryTime.plusMinutes(RE_ENTRY_THRESHOLD_MINUTES));
    }

    private static StoreEntryId requireId(StoreEntryId id) {
        if (Objects.isNull(id)) {
            throw new DomainException(STORE_ENTRY_ID_REQUIRED_ERROR);
        }
        return id;
    }

    private static void validateCourierId(CourierId courierId) {
        if (Objects.isNull(courierId)) {
            throw new DomainException(STORE_ENTRY_COURIER_ID_REQUIRED_ERROR);
        }
    }

    private static void validateStoreId(StoreId storeId) {
        if (Objects.isNull(storeId)) {
            throw new DomainException(STORE_ENTRY_STORE_ID_REQUIRED_ERROR);
        }
    }

    private static void validateEntryTime(LocalDateTime entryTime) {
        if (Objects.isNull(entryTime)) {
            throw new DomainException(STORE_ENTRY_TIME_REQUIRED_ERROR);
        }
    }

    private static void validateNow(LocalDateTime now) {
        if (Objects.isNull(now)) {
            throw new DomainException(STORE_ENTRY_NOW_REQUIRED_ERROR);
        }
    }

    public CourierId getCourierId() {
        return courierId;
    }

    public StoreId getStoreId() {
        return storeId;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private StoreEntryId storeEntryId;
        private CourierId courierId;
        private StoreId storeId;
        private LocalDateTime entryTime;

        public Builder storeEntryId(StoreEntryId val) {
            storeEntryId = val;
            return this;
        }

        public Builder courierId(CourierId val) {
            courierId = val;
            return this;
        }

        public Builder storeId(StoreId val) {
            storeId = val;
            return this;
        }

        public Builder entryTime(LocalDateTime val) {
            entryTime = val;
            return this;
        }

        public StoreEntry build() {
            return new StoreEntry(this);
        }
    }
}
