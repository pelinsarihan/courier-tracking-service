package domain.shared.valueobject;

import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class LocationTest {

    @Test
    void constructor_Should_RejectCoordinates_When_LatitudeIsNaN() {
        // given
        double latitude = Double.NaN;
        double longitude = 29.0;

        // when / then
        assertThatThrownBy(() -> new Location(latitude, longitude))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1920));
    }

    @Test
    void constructor_Should_RejectCoordinates_When_LongitudeIsInfinite() {
        // given
        double latitude = 40.0;
        double longitude = Double.POSITIVE_INFINITY;

        // when / then
        assertThatThrownBy(() -> new Location(latitude, longitude))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1920));
    }

    @Test
    void constructor_Should_RejectCoordinates_When_LatitudeAbove90() {
        // given
        double latitude = 90.0001;
        double longitude = 29.0;

        // when / then
        assertThatThrownBy(() -> new Location(latitude, longitude))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1921));
    }

    @Test
    void constructor_Should_RejectCoordinates_When_LongitudeBelowMinus180() {
        // given
        double latitude = 40.0;
        double longitude = -180.0001;

        // when / then
        assertThatThrownBy(() -> new Location(latitude, longitude))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1921));
    }

    @Test
    void constructor_Should_AcceptCoordinates_When_AtBoundaryExtremes() {
        // given
        double latitude = 90.0;
        double longitude = 180.0;

        // when
        Location location = new Location(latitude, longitude);

        // then
        assertThat(location.latitude()).isEqualTo(90.0);
        assertThat(location.longitude()).isEqualTo(180.0);
    }

    @Test
    void calculateDistance_Should_ReturnZero_When_SamePoint() {
        // given
        Location point = new Location(40.99, 29.12);

        // when
        double distance = point.calculateDistance(point);

        // then
        assertThat(distance).isCloseTo(0.0, within(1e-9));
    }

    @Test
    void calculateDistance_Should_ReturnHaversineDistance_When_PointsAreOneDegreeApart() {
        // given
        Location south = new Location(40.0, 29.0);
        Location north = new Location(41.0, 29.0);

        // when
        double distance = south.calculateDistance(north);

        // then
        assertThat(distance).isCloseTo(111.0, within(2.0));
    }

    @Test
    void equals_Should_ReturnTrue_When_SameCoordinates() {
        // given
        Location first = new Location(40.99, 29.12);
        Location second = new Location(40.99, 29.12);

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isTrue();
        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void equals_Should_ReturnFalse_When_DifferentCoordinates() {
        // given
        Location first = new Location(40.99, 29.12);
        Location second = new Location(41.00, 29.12);

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isFalse();
    }
}
