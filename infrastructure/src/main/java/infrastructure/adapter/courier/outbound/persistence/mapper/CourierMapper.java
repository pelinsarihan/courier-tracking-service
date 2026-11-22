package infrastructure.adapter.courier.outbound.persistence.mapper;

import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;
import domain.courier.valueobject.CourierName;
import infrastructure.adapter.courier.outbound.persistence.entity.CourierJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CourierMapper {

    public Courier toDomain(CourierJpaEntity entity) {
        return Courier.builder()
                .courierId(new CourierId(entity.getId()))
                .courierName(new CourierName(entity.getFirstName(), entity.getLastName()))
                .build();
    }

    public CourierJpaEntity toJpaEntity(Courier courier) {
        return CourierJpaEntity.builder()
                .id(courier.getId().getValue())
                .firstName(courier.getCourierName().firstName())
                .lastName(courier.getCourierName().lastName())
                .build();
    }
}
