package domain.courier.valueobject;

import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierIdTest {

    @Test
    void constructor_Should_RejectId_When_ValueIsNull() {
        // when / then
        assertThatThrownBy(() -> new CourierId(null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1901));
    }

    @Test
    void getValue_Should_ReturnUuid_When_Constructed() {
        // given
        UUID value = UUID.randomUUID();

        // when
        CourierId courierId = new CourierId(value);

        // then
        assertThat(courierId.getValue()).isEqualTo(value);
    }

    @Test
    void equals_Should_ReturnTrue_When_SameUuid() {
        // given
        UUID value = UUID.randomUUID();
        CourierId first = new CourierId(value);
        CourierId second = new CourierId(value);

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isTrue();
        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void equals_Should_ReturnFalse_When_DifferentUuid() {
        // given
        CourierId first = new CourierId(UUID.randomUUID());
        CourierId second = new CourierId(UUID.randomUUID());

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isFalse();
    }
}
