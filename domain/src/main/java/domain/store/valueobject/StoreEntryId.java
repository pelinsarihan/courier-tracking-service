package domain.store.valueobject;

import domain.shared.valueobject.BaseId;

import java.util.UUID;

public class StoreEntryId extends BaseId<UUID> {
    public StoreEntryId(UUID value) {
        super(value);
    }
}
