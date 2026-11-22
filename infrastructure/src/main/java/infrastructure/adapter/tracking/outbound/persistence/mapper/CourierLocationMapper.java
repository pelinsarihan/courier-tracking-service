package infrastructure.adapter.tracking.outbound.persistence.mapper;

import domain.courier.valueobject.CourierId;
import domain.shared.valueobject.Distance;
import domain.shared.valueobject.Location;
import domain.tracking.entity.CourierLocation;
import domain.tracking.valueobject.CourierLocationId;
import infrastructure.adapter.tracking.outbound.persistence.entity.CourierLocationJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CourierLocationMapper {

    public CourierLocation toDomain(CourierLocationJpaEntity entity) {
        return CourierLocation.builder()
                .courierLocationId(new CourierLocationId(entity.getId()))
                .courierId(new CourierId(entity.getCourierId()))
                .location(new Location(entity.getLatitude(), entity.getLongitude()))
                .travelDistance(new Distance(entity.getTravelDistance()))
                .recordedAt(entity.getRecordedAt())
                .build();
    }

    public CourierLocationJpaEntity toJpaEntity(CourierLocation reading) {
        return CourierLocationJpaEntity.builder()
                .id(reading.getId().getValue())
                .courierId(reading.getCourierId().getValue())
                .latitude(reading.getLocation().latitude())
                .longitude(reading.getLocation().longitude())
                .travelDistance(reading.getTravelDistance().kilometers())
                .recordedAt(reading.getRecordedAt())
                .build();
    }
}
