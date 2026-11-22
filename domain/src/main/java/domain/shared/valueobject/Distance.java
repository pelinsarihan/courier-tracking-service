package domain.shared.valueobject;

import domain.shared.exception.DomainException;

import static domain.shared.exception.constant.DomainErrorEnum.INVALID_DISTANCE_NEGATIVE_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.INVALID_DISTANCE_NOT_FINITE_ERROR;

public final class Distance {

    public static final Distance ZERO = new Distance(0.0);

    private final double kilometers;

    public Distance(double kilometers) {
        if (Double.isNaN(kilometers) || Double.isInfinite(kilometers)) {
            throw new DomainException(INVALID_DISTANCE_NOT_FINITE_ERROR);
        }
        if (kilometers < 0.0) {
            throw new DomainException(INVALID_DISTANCE_NEGATIVE_ERROR);
        }
        this.kilometers = kilometers;
    }

    public double kilometers() {
        return kilometers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Distance other)) return false;
        return Double.compare(kilometers, other.kilometers) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(kilometers);
    }
}
