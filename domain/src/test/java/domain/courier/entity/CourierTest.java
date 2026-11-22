package domain.courier.entity;

import domain.courier.valueobject.CourierName;
import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierTest {

    @Test
    void register_Should_GenerateIdAndStoreName_When_ValidName() {
        // given
        CourierName name = new CourierName("CourierFirstName", "CourierLastName");

        // when
        Courier courier = Courier.register(name);

        // then
        assertThat(courier.getId()).isNotNull();
        assertThat(courier.getId().getValue()).isNotNull();
        assertThat(courier.getCourierName()).isEqualTo(name);
    }

    @Test
    void register_Should_RejectRegistration_When_NameIsNull() {
        // when / then
        assertThatThrownBy(() -> Courier.register(null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1003));
    }

    @Test
    void register_Should_RegisterNoEvents_When_CourierCreated() {
        // given
        CourierName name = new CourierName("CourierFirstName", "CourierLastName");

        // when
        Courier courier = Courier.register(name);

        // then
        assertThat(courier.pullDomainEvents()).isEmpty();
    }
}
