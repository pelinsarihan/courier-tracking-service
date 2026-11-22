package domain.shared.valueobject;

import domain.shared.exception.DomainException;

import java.util.Objects;

import static domain.shared.exception.constant.DomainErrorEnum.ID_REQUIRED_ERROR;

public abstract class BaseId<T> {
    private final T value;

    protected BaseId(T value) {
        if (Objects.isNull(value)) {
            throw new DomainException(ID_REQUIRED_ERROR);
        }
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseId<?> baseId = (BaseId<?>) o;
        return Objects.equals(value, baseId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
