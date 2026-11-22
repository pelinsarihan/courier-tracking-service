package application.support;

import application.store.port.outbound.StoreEntryPersistencePort;
import domain.courier.valueobject.CourierId;
import domain.store.entity.StoreEntry;
import domain.store.valueobject.StoreId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class InMemoryStoreEntryPersistencePort implements StoreEntryPersistencePort {

    private final List<StoreEntry> entries = new ArrayList<>();

    @Override
    public Optional<LocalDateTime> findLastEntryTime(CourierId courierId, StoreId storeId) {
        return entries.stream()
                .filter(entry -> entry.getCourierId().getValue().equals(courierId.getValue())
                        && entry.getStoreId().getValue().equals(storeId.getValue()))
                .map(StoreEntry::getEntryTime)
                .max(Comparator.naturalOrder());
    }

    @Override
    public void save(StoreEntry storeEntry) {
        entries.add(storeEntry);
    }

    public int size() {
        return entries.size();
    }

    public List<StoreEntry> getEntries() {
        return entries;
    }
}
