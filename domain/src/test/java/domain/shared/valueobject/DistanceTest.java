package domain.shared.valueobject;

import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DistanceTest {

    @Test
    void zero_Should_HaveZeroKilometers_When_Accessed() {
        // given / when
        double kilometers = Distance.ZERO.kilometers();

        // then
        assertThat(kilometers).isEqualTo(0.0);
    }

    @Test
    void constructor_Should_RejectDistance_When_KilometersIsNaN() {
        // given
        double kilometers = Double.NaN;

        // when / then
        assertThatThrownBy(() -> new Distance(kilometers))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1910));
    }

    @Test
    void constructor_Should_RejectDistance_When_KilometersIsInfinite() {
        // given
        double kilometers = Double.POSITIVE_INFINITY;

        // when / then
        assertThatThrownBy(() -> new Distance(kilometers))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1910));
    }

    @Test
    void constructor_Should_RejectDistance_When_KilometersIsNegative() {
        // given
        double kilometers = -0.0001;

        // when / then
        assertThatThrownBy(() -> new Distance(kilometers))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1911));
    }

    @Test
    void constructor_Should_AcceptDistance_When_KilometersIsZero() {
        // given
        double kilometers = 0.0;

        // when
        Distance distance = new Distance(kilometers);

        // then
        assertThat(distance.kilometers()).isEqualTo(0.0);
    }

    @Test
    void constructor_Should_AcceptDistance_When_KilometersIsPositive() {
        // given
        double kilometers = 12.5;

        // when
        Distance distance = new Distance(kilometers);

        // then
        assertThat(distance.kilometers()).isEqualTo(12.5);
    }

    @Test
    void equals_Should_ReturnTrue_When_SameKilometers() {
        // given
        Distance first = new Distance(3.3);
        Distance second = new Distance(3.3);

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isTrue();
        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void equals_Should_ReturnFalse_When_DifferentKilometers() {
        // given
        Distance first = new Distance(3.3);
        Distance second = new Distance(4.4);

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isFalse();
    }
}
