package domain.store.valueobject;

import domain.shared.valueobject.BaseId;

import java.util.UUID;

public class StoreId extends BaseId<UUID> {
    public StoreId(UUID value) {
        super(value);
    }
}
