package domain.store.service;

import domain.courier.valueobject.CourierId;
import domain.shared.exception.DomainException;
import domain.shared.valueobject.Location;
import domain.store.entity.Store;
import domain.store.entity.StoreEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoreEntryDomainServiceTest {

    private static final LocalDateTime RECORDED_AT = LocalDateTime.of(2026, 1, 1, 12, 0, 0);

    private final StoreEntryDomainService service = new StoreEntryDomainService();
    private final CourierId courierId = new CourierId(UUID.randomUUID());
    private final Location storeLocation = new Location(40.99, 29.12);
    private final Store store = Store.create("S", storeLocation);

    @Test
    void logStoreEntry_Should_RejectArguments_When_CourierIdIsNull() {
        // when / then
        assertThatThrownBy(() -> service.logStoreEntry(null, store, storeLocation, RECORDED_AT, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1220));
    }

    @Test
    void logStoreEntry_Should_RejectArguments_When_StoreIsNull() {
        // when / then
        assertThatThrownBy(() -> service.logStoreEntry(courierId, null, storeLocation, RECORDED_AT, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1220));
    }

    @Test
    void logStoreEntry_Should_RejectArguments_When_CurrentLocationIsNull() {
        // when / then
        assertThatThrownBy(() -> service.logStoreEntry(courierId, store, null, RECORDED_AT, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1220));
    }

    @Test
    void logStoreEntry_Should_RejectArguments_When_RecordedAtIsNull() {
        // when / then
        assertThatThrownBy(() -> service.logStoreEntry(courierId, store, storeLocation, null, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1220));
    }

    @Test
    void logStoreEntry_Should_ReturnEmpty_When_CourierOutsideStore() {
        // given
        Location farAway = new Location(41.5, 30.0);

        // when
        Optional<StoreEntry> result = service.logStoreEntry(courierId, store, farAway, RECORDED_AT, null);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void logStoreEntry_Should_ReturnEmpty_When_WithinReentryWindow() {
        // given
        LocalDateTime lastEntryTime = RECORDED_AT; // now-before-plus1min => within window

        // when
        Optional<StoreEntry> result = service.logStoreEntry(courierId, store, storeLocation, RECORDED_AT, lastEntryTime);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void logStoreEntry_Should_LogStoreEntry_When_InsideAndNoLastEntry() {
        // when
        Optional<StoreEntry> result = service.logStoreEntry(courierId, store, storeLocation, RECORDED_AT, null);

        // then
        assertThat(result).isPresent();
        StoreEntry entry = result.get();
        assertThat(entry.getStoreId()).isEqualTo(store.getId());
        assertThat(entry.getEntryTime()).isEqualTo(RECORDED_AT);
    }
}
