package domain.shared.valueobject;

import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoundingBoxTest {

    @Test
    void constructor_Should_RejectBounds_When_BoundIsNaN() {
        // given
        double minLat = Double.NaN;

        // when / then
        assertThatThrownBy(() -> new BoundingBox(minLat, 41.0, 29.0, 30.0))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1930));
    }

    @Test
    void constructor_Should_RejectBounds_When_BoundIsInfinite() {
        // given
        double maxLng = Double.POSITIVE_INFINITY;

        // when / then
        assertThatThrownBy(() -> new BoundingBox(40.0, 41.0, 29.0, maxLng))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1930));
    }

    @Test
    void constructor_Should_RejectBounds_When_MinLatAboveMaxLat() {
        // given
        double minLat = 42.0;
        double maxLat = 41.0;

        // when / then
        assertThatThrownBy(() -> new BoundingBox(minLat, maxLat, 29.0, 30.0))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1931));
    }

    @Test
    void constructor_Should_RejectBounds_When_MinLngAboveMaxLng() {
        // given
        double minLng = 31.0;
        double maxLng = 30.0;

        // when / then
        assertThatThrownBy(() -> new BoundingBox(40.0, 41.0, minLng, maxLng))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1931));
    }

    @Test
    void constructor_Should_StoreBounds_When_Valid() {
        // given
        double minLat = 40.0;
        double maxLat = 41.0;
        double minLng = 29.0;
        double maxLng = 30.0;

        // when
        BoundingBox box = new BoundingBox(minLat, maxLat, minLng, maxLng);

        // then
        assertThat(box.minLat()).isEqualTo(40.0);
        assertThat(box.maxLat()).isEqualTo(41.0);
        assertThat(box.minLng()).isEqualTo(29.0);
        assertThat(box.maxLng()).isEqualTo(30.0);
    }

    @Test
    void constructor_Should_ContainCenter_When_BuiltFromCenterAndRadius() {
        // given
        double latitude = 40.99;
        double longitude = 29.12;
        double radiusKm = 0.1;

        // when
        BoundingBox box = new BoundingBox(new Location(latitude, longitude), radiusKm);

        // then
        assertThat(box.minLat()).isLessThanOrEqualTo(latitude);
        assertThat(box.maxLat()).isGreaterThanOrEqualTo(latitude);
        assertThat(box.minLng()).isLessThanOrEqualTo(longitude);
        assertThat(box.maxLng()).isGreaterThanOrEqualTo(longitude);
    }
}
