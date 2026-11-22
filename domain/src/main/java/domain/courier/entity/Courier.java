package domain.courier.entity;

import domain.courier.valueobject.CourierId;
import domain.courier.valueobject.CourierName;
import domain.shared.entity.AggregateRoot;
import domain.shared.exception.DomainException;

import java.util.Objects;
import java.util.UUID;

import static domain.shared.exception.constant.DomainErrorEnum.COURIER_ID_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_NAME_REQUIRED_ERROR;

public class Courier extends AggregateRoot<CourierId> {

    private final CourierName courierName;

    private Courier(Builder builder) {
        super(requireId(builder.courierId));
        validateCourierName(builder.courierName);
        this.courierName = builder.courierName;
    }

    public static Courier register(CourierName name) {
        return Courier.builder()
                .courierId(new CourierId(UUID.randomUUID()))
                .courierName(name)
                .build();
    }

    private static CourierId requireId(CourierId id) {
        if (Objects.isNull(id)) {
            throw new DomainException(COURIER_ID_REQUIRED_ERROR);
        }
        return id;
    }

    private static void validateCourierName(CourierName courierName) {
        if (Objects.isNull(courierName)) {
            throw new DomainException(COURIER_NAME_REQUIRED_ERROR);
        }
    }

    public CourierName getCourierName() {
        return courierName;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private CourierId courierId;
        private CourierName courierName;

        public Builder courierId(CourierId val) {
            courierId = val;
            return this;
        }

        public Builder courierName(CourierName val) {
            courierName = val;
            return this;
        }

        public Courier build() {
            return new Courier(this);
        }
    }
}
