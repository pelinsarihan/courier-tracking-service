package domain.store.entity;

import domain.shared.entity.AggregateRoot;
import domain.shared.exception.DomainException;
import domain.shared.valueobject.Location;
import domain.store.valueobject.StoreId;

import java.util.Objects;
import java.util.UUID;

import static domain.shared.exception.constant.DomainErrorEnum.INVALID_STORE_NAME_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_COURIER_LOCATION_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_ID_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.STORE_LOCATION_REQUIRED_ERROR;

public class Store extends AggregateRoot<StoreId> {

    public static final double ENTRY_RADIUS_KM = 0.1;

    private String name;
    private Location location;

    private Store(Builder builder) {
        super(requireId(builder.storeId));
        validateName(builder.name);
        validateLocation(builder.location);

        this.name = builder.name;
        this.location = builder.location;
    }

    public static Store create(String name, Location location) {
        return Store.builder()
                .storeId(new StoreId(UUID.randomUUID()))
                .name(name)
                .location(location)
                .build();
    }

    public void rename(String newName) {
        validateName(newName);
        this.name = newName;
    }

    public void relocate(Location newLocation) {
        validateLocation(newLocation);
        this.location = newLocation;
    }

    public boolean isCourierInside(Location courierLocation) {
        validateCourierLocation(courierLocation);
        return this.location.calculateDistance(courierLocation) <= ENTRY_RADIUS_KM;
    }

    private static StoreId requireId(StoreId id) {
        if (Objects.isNull(id)) {
            throw new DomainException(STORE_ID_REQUIRED_ERROR);
        }
        return id;
    }

    private static void validateName(String name) {
        if (Objects.isNull(name) || name.isBlank()) {
            throw new DomainException(INVALID_STORE_NAME_ERROR);
        }
    }

    private static void validateLocation(Location location) {
        if (Objects.isNull(location)) {
            throw new DomainException(STORE_LOCATION_REQUIRED_ERROR);
        }
    }

    private static void validateCourierLocation(Location courierLocation) {
        if (Objects.isNull(courierLocation)) {
            throw new DomainException(STORE_COURIER_LOCATION_REQUIRED_ERROR);
        }
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private StoreId storeId;
        private String name;
        private Location location;

        public Builder storeId(StoreId value) {
            storeId = value;
            return this;
        }

        public Builder name(String value) {
            name = value;
            return this;
        }

        public Builder location(Location value) {
            location = value;
            return this;
        }

        public Store build() {
            return new Store(this);
        }
    }
}
