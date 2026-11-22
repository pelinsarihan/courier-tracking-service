package infrastructure.adapter.store.outbound.persistence.mapper;

import domain.shared.valueobject.Location;
import domain.store.entity.Store;
import domain.store.valueobject.StoreId;
import infrastructure.adapter.store.outbound.persistence.entity.StoreJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class StoreMapper {

    public Store toDomain(StoreJpaEntity entity) {
        return Store.builder()
                .storeId(new StoreId(entity.getId()))
                .name(entity.getName())
                .location(new Location(entity.getLatitude(), entity.getLongitude()))
                .build();
    }

    public StoreJpaEntity toJpaEntity(Store store) {
        return StoreJpaEntity.builder()
                .id(store.getId().getValue())
                .name(store.getName())
                .latitude(store.getLocation().latitude())
                .longitude(store.getLocation().longitude())
                .build();
    }
}
