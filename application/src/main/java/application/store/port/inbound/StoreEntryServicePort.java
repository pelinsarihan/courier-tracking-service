package application.store.port.inbound;

import java.time.LocalDateTime;
import java.util.UUID;

public interface StoreEntryServicePort {

    void logStoreEntry(UUID courierId, double latitude, double longitude, LocalDateTime recordedAt);
}
