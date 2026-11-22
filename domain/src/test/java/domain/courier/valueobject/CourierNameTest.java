package domain.courier.valueobject;

import domain.shared.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierNameTest {

    @Test
    void constructor_Should_RejectName_When_FirstNameIsNull() {
        // when / then
        assertThatThrownBy(() -> new CourierName(null, "CourierLastName"))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1000));
    }

    @Test
    void constructor_Should_RejectName_When_FirstNameIsBlank() {
        // when / then
        assertThatThrownBy(() -> new CourierName("   ", "CourierLastName"))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1000));
    }

    @Test
    void constructor_Should_RejectName_When_LastNameIsNull() {
        // when / then
        assertThatThrownBy(() -> new CourierName("CourierFirstName", null))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1001));
    }

    @Test
    void constructor_Should_RejectName_When_LastNameIsBlank() {
        // when / then
        assertThatThrownBy(() -> new CourierName("CourierFirstName", "   "))
                .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getCode()).isEqualTo(1001));
    }

    @Test
    void constructor_Should_StoreBothNames_When_Valid() {
        // given
        String firstName = "CourierFirstName";
        String lastName = "CourierLastName";

        // when
        CourierName name = new CourierName(firstName, lastName);

        // then
        assertThat(name.firstName()).isEqualTo("CourierFirstName");
        assertThat(name.lastName()).isEqualTo("CourierLastName");
    }

    @Test
    void equals_Should_ReturnTrue_When_SameNames() {
        // given
        CourierName first = new CourierName("CourierFirstName", "CourierLastName");
        CourierName second = new CourierName("CourierFirstName", "CourierLastName");

        // when
        boolean equal = first.equals(second);

        // then
        assertThat(equal).isTrue();
        assertThat(first).hasSameHashCodeAs(second);
    }
}
