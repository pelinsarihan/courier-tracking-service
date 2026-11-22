package infrastructure.adapter.tracking.inbound.listener;

import application.store.port.inbound.StoreEntryServicePort;
import domain.tracking.event.CourierLocationRecordedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class CourierLocationListener {

    private final StoreEntryServicePort storeEntryServicePort;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void listen(CourierLocationRecordedEvent event) {
        log.info("Received CourierLocationRecordedEvent eventId={} eventDate={} courierId={}",
                event.eventId(), event.eventDate(), event.courierId());
        try {
            storeEntryServicePort.logStoreEntry(
                    event.courierId(),
                    event.latitude(),
                    event.longitude(),
                    event.recordedAt());
        } catch (Exception ex) {
            log.error("Store-entry detection failed for eventId={} courierId={}; skipping (at-most-once)",
                    event.eventId(), event.courierId(), ex);
        }
    }
}
