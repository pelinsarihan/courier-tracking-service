package domain.tracking.entity;

import domain.courier.valueobject.CourierId;
import domain.shared.entity.AggregateRoot;
import domain.shared.exception.DomainException;
import domain.shared.valueobject.Distance;
import domain.shared.valueobject.Location;
import domain.tracking.event.CourierLocationRecordedEvent;
import domain.tracking.valueobject.CourierLocationId;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_COURIER_ID_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_ID_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_LOCATION_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_NOW_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_RECORDED_AT_IN_FUTURE_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_RECORDED_AT_NOT_AFTER_PREVIOUS_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_RECORDED_AT_REQUIRED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.COURIER_LOCATION_TRAVEL_DISTANCE_REQUIRED_ERROR;

public class CourierLocation extends AggregateRoot<CourierLocationId> {

    private final CourierId courierId;
    private final Location location;
    private final Distance travelDistance;
    private final LocalDateTime recordedAt;

    private CourierLocation(Builder builder) {

        super(requireId(builder.courierLocationId));

        validateCourierId(builder.courierId);
        validateLocation(builder.location);
        validateTravelDistance(builder.travelDistance);
        validateRecordedAt(builder.recordedAt);

        this.courierId = builder.courierId;
        this.location = builder.location;
        this.travelDistance = builder.travelDistance;
        this.recordedAt = builder.recordedAt;
    }

    public static CourierLocation recordLocation(
            CourierId courierId,
            Location location,
            LocalDateTime recordedAt,
            CourierLocation previousCourierLocation,
            LocalDateTime now) {

        validateCourierId(courierId);
        validateLocation(location);
        validateRecordedAt(recordedAt);
        validateNow(now);
        validateTimeline(recordedAt, previousCourierLocation, now);

        Distance segmentDistance = calculateSegmentDistance(location, previousCourierLocation);
        CourierLocation courierLocation = CourierLocation.builder()
                .courierLocationId(new CourierLocationId(UUID.randomUUID()))
                .courierId(courierId)
                .location(location)
                .travelDistance(segmentDistance)
                .recordedAt(recordedAt)
                .build();

        courierLocation.registerEvent(new CourierLocationRecordedEvent(
                courierId.getValue(),
                location.latitude(),
                location.longitude(),
                recordedAt,
                now));

        return courierLocation;
    }

    private static CourierLocationId requireId(CourierLocationId id) {
        if (Objects.isNull(id)) {
            throw new DomainException(COURIER_LOCATION_ID_REQUIRED_ERROR);
        }
        return id;
    }

    private static void validateRecordedAt(LocalDateTime recordedAt) {
        if (Objects.isNull(recordedAt)) {
            throw new DomainException(COURIER_LOCATION_RECORDED_AT_REQUIRED_ERROR);
        }
    }

    private static void validateTravelDistance(Distance travelDistance) {
        if (Objects.isNull(travelDistance)) {
            throw new DomainException(COURIER_LOCATION_TRAVEL_DISTANCE_REQUIRED_ERROR);
        }
    }

    private static void validateLocation(Location location) {
        if (Objects.isNull(location)) {
            throw new DomainException(COURIER_LOCATION_LOCATION_REQUIRED_ERROR);
        }
    }

    private static void validateCourierId(CourierId courierId) {
        if (Objects.isNull(courierId)) {
            throw new DomainException(COURIER_LOCATION_COURIER_ID_REQUIRED_ERROR);
        }
    }

    private static void validateNow(LocalDateTime now) {
        if (Objects.isNull(now)) {
            throw new DomainException(COURIER_LOCATION_NOW_REQUIRED_ERROR);
        }
    }

    private static void validateTimeline(LocalDateTime recordedAt, CourierLocation previous, LocalDateTime now) {
        if (recordedAt.isAfter(now)) {
            throw new DomainException(COURIER_LOCATION_RECORDED_AT_IN_FUTURE_ERROR);
        }
        if (Objects.nonNull(previous) && !recordedAt.isAfter(previous.getRecordedAt())) {
            throw new DomainException(COURIER_LOCATION_RECORDED_AT_NOT_AFTER_PREVIOUS_ERROR);
        }
    }

    private static Distance calculateSegmentDistance(Location current, CourierLocation previous) {
        if (Objects.isNull(previous)) {
            return Distance.ZERO;
        }
        return new Distance(previous.getLocation().calculateDistance(current));
    }

    public CourierId getCourierId() {
        return courierId;
    }

    public Location getLocation() {
        return location;
    }

    public Distance getTravelDistance() {
        return travelDistance;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private CourierLocationId courierLocationId;
        private CourierId courierId;
        private Location location;
        private Distance travelDistance;
        private LocalDateTime recordedAt;

        public Builder courierLocationId(CourierLocationId val) {
            courierLocationId = val;
            return this;
        }

        public Builder courierId(CourierId val) {
            courierId = val;
            return this;
        }

        public Builder location(Location val) {
            location = val;
            return this;
        }

        public Builder travelDistance(Distance val) {
            travelDistance = val;
            return this;
        }

        public Builder recordedAt(LocalDateTime val) {
            recordedAt = val;
            return this;
        }

        public CourierLocation build() {
            return new CourierLocation(this);
        }
    }
}
