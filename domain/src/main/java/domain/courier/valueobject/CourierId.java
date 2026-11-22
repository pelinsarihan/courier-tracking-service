package domain.courier.valueobject;

import domain.shared.valueobject.BaseId;

import java.util.UUID;

public class CourierId extends BaseId<UUID> {
    public CourierId(UUID value) {
        super(value);
    }
}
