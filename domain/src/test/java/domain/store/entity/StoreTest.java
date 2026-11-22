package domain.store.entity;

import domain.shared.exception.DomainException;
import domain.shared.valueobject.Location;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoreTest {

    private final Location location = new Location(40.99, 29.12);

    @Test
    void create_Should_GenerateIdAndSetFields_When_ValidInput() {
        // given
        String name = "Atasehir Store";

        // when
        Store store = Store.create(name, location);

        // then
        assertThat(store.getId()).isNotNull();
        assertThat(store.getName()).isEqualTo(name);
        assertThat(store.getLocation()).isEqualTo(location);
        assertThat(Store.ENTRY_RADIUS_KM).isEqualTo(0.1);
    }

    @Test
    void create_Should_RejectStore_When_NameIsNull() {
        // when / then
        assertThatThrownBy(() -> Store.create(null, location))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1201));
    }

    @Test
    void create_Should_RejectStore_When_NameIsBlank() {
        // when / then
        assertThatThrownBy(() -> Store.create("   ", location))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1201));
    }

    @Test
    void create_Should_RejectStore_When_LocationIsNull() {
        // when / then
        assertThatThrownBy(() -> Store.create("S", null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1202));
    }

    @Test
    void rename_Should_UpdateName_When_ValidName() {
        // given
        Store store = Store.create("Old", location);

        // when
        store.rename("New");

        // then
        assertThat(store.getName()).isEqualTo("New");
    }

    @Test
    void rename_Should_RejectRename_When_NameIsNull() {
        // given
        Store store = Store.create("Old", location);

        // when / then
        assertThatThrownBy(() -> store.rename(null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1201));
    }

    @Test
    void rename_Should_RejectRename_When_NameIsBlank() {
        // given
        Store store = Store.create("Old", location);

        // when / then
        assertThatThrownBy(() -> store.rename("  "))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1201));
    }

    @Test
    void relocate_Should_UpdateLocation_When_ValidLocation() {
        // given
        Store store = Store.create("S", location);
        Location newLocation = new Location(41.00, 29.13);

        // when
        store.relocate(newLocation);

        // then
        assertThat(store.getLocation()).isEqualTo(newLocation);
    }

    @Test
    void relocate_Should_RejectRelocate_When_LocationIsNull() {
        // given
        Store store = Store.create("S", location);

        // when / then
        assertThatThrownBy(() -> store.relocate(null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1202));
    }

    @Test
    void isCourierInside_Should_ReturnTrue_When_LocationWithinRadius() {
        // given
        Store store = Store.create("S", location);

        // when
        boolean inside = store.isCourierInside(new Location(40.99, 29.12));

        // then
        assertThat(inside).isTrue();
    }

    @Test
    void isCourierInside_Should_ReturnFalse_When_LocationOutsideRadius() {
        // given
        Store store = Store.create("S", location);

        // when
        boolean inside = store.isCourierInside(new Location(41.5, 30.0));

        // then
        assertThat(inside).isFalse();
    }

    @Test
    void isCourierInside_Should_RejectCheck_When_LocationIsNull() {
        // given
        Store store = Store.create("S", location);

        // when / then
        assertThatThrownBy(() -> store.isCourierInside(null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1203));
    }
}
