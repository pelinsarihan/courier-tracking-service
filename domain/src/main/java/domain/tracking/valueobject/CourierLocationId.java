package domain.tracking.valueobject;

import domain.shared.valueobject.BaseId;

import java.util.UUID;

public class CourierLocationId extends BaseId<UUID> {
    public CourierLocationId(UUID value) {
        super(value);
    }
}
