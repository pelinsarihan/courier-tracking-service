package domain.courier.valueobject;

import domain.shared.exception.DomainException;

import java.util.Objects;

import static domain.shared.exception.constant.DomainErrorEnum.INVALID_COURIER_FIRST_NAME_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.INVALID_COURIER_LAST_NAME_ERROR;

public final class CourierName {

    private final String firstName;
    private final String lastName;

    public CourierName(String firstName, String lastName) {
        if (Objects.isNull(firstName) || firstName.isBlank()) {
            throw new DomainException(INVALID_COURIER_FIRST_NAME_ERROR);
        }
        if (Objects.isNull(lastName) || lastName.isBlank()) {
            throw new DomainException(INVALID_COURIER_LAST_NAME_ERROR);
        }
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String firstName() {
        return firstName;
    }

    public String lastName() {
        return lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CourierName other)) return false;
        return Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName);
    }
}
