package domain.store.entity;

import domain.courier.valueobject.CourierId;
import domain.shared.exception.DomainException;
import domain.store.valueobject.StoreId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoreEntryTest {

    private static final LocalDateTime ENTRY_TIME = LocalDateTime.of(2026, 1, 1, 12, 0, 0);

    private final CourierId courierId = new CourierId(UUID.randomUUID());
    private final StoreId storeId = new StoreId(UUID.randomUUID());

    @Test
    void create_Should_GenerateIdAndSetFields_When_ValidInput() {
        // when
        StoreEntry entry = StoreEntry.create(courierId, storeId, ENTRY_TIME);

        // then
        assertThat(entry.getId()).isNotNull();
        assertThat(entry.getCourierId()).isEqualTo(courierId);
        assertThat(entry.getStoreId()).isEqualTo(storeId);
        assertThat(entry.getEntryTime()).isEqualTo(ENTRY_TIME);
    }

    @Test
    void create_Should_RejectStoreEntry_When_CourierIdIsNull() {
        // when / then
        assertThatThrownBy(() -> StoreEntry.create(null, storeId, ENTRY_TIME))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1211));
    }

    @Test
    void create_Should_RejectStoreEntry_When_StoreIdIsNull() {
        // when / then
        assertThatThrownBy(() -> StoreEntry.create(courierId, null, ENTRY_TIME))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1212));
    }

    @Test
    void create_Should_RejectStoreEntry_When_EntryTimeIsNull() {
        // when / then
        assertThatThrownBy(() -> StoreEntry.create(courierId, storeId, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1213));
    }

    @Test
    void isWithinReentryWindow_Should_RejectCheck_When_NowIsNull() {
        // when / then
        assertThatThrownBy(() -> StoreEntry.isWithinReentryWindow(ENTRY_TIME, null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1214));
    }

    @Test
    void isWithinReentryWindow_Should_ReturnFalse_When_LastEntryTimeIsNull() {
        // when
        boolean within = StoreEntry.isWithinReentryWindow(null, ENTRY_TIME);

        // then
        assertThat(within).isFalse();
    }

    @Test
    void isWithinReentryWindow_Should_ReturnTrue_When_WithinOneMinute() {
        // given
        LocalDateTime now = ENTRY_TIME.plusSeconds(30);

        // when
        boolean within = StoreEntry.isWithinReentryWindow(ENTRY_TIME, now);

        // then
        assertThat(within).isTrue();
    }

    @Test
    void isWithinReentryWindow_Should_ReturnFalse_When_ExactlyOneMinute() {
        // given
        LocalDateTime now = ENTRY_TIME.plusMinutes(1);

        // when
        boolean within = StoreEntry.isWithinReentryWindow(ENTRY_TIME, now);

        // then
        assertThat(within).isFalse();
    }

    @Test
    void isWithinReentryWindow_Should_ReturnFalse_When_AfterOneMinute() {
        // given
        LocalDateTime now = ENTRY_TIME.plusMinutes(2);

        // when
        boolean within = StoreEntry.isWithinReentryWindow(ENTRY_TIME, now);

        // then
        assertThat(within).isFalse();
    }
}
