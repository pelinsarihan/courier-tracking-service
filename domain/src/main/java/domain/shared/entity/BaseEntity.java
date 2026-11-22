package domain.shared.entity;

import domain.shared.exception.DomainException;

import java.util.Objects;

import static domain.shared.exception.constant.DomainErrorEnum.ENTITY_ID_REQUIRED_ERROR;

public abstract class BaseEntity<ID> {
    private final ID id;

    protected BaseEntity(ID id) {
        if (Objects.isNull(id)) {
            throw new DomainException(ENTITY_ID_REQUIRED_ERROR);
        }
        this.id = id;
    }

    public ID getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity<?> that = (BaseEntity<?>) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
