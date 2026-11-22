package infrastructure.adapter.store.outbound.persistence;

import application.store.port.outbound.StorePersistencePort;
import domain.shared.valueobject.BoundingBox;
import domain.store.entity.Store;
import domain.store.valueobject.StoreId;
import infrastructure.adapter.store.outbound.persistence.mapper.StoreMapper;
import infrastructure.adapter.store.outbound.persistence.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StorePersistenceAdapter implements StorePersistencePort {

    private final StoreRepository storeRepository;
    private final StoreMapper mapper;

    @Override
    public List<Store> findAll() {
        return storeRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Store> findById(StoreId storeId) {
        return storeRepository.findById(storeId.getValue()).map(mapper::toDomain);
    }

    @Override
    public Store save(Store store) {
        return mapper.toDomain(storeRepository.save(mapper.toJpaEntity(store)));
    }

    @Override
    public void deleteById(StoreId storeId) {
        storeRepository.deleteById(storeId.getValue());
    }

    @Override
    public List<Store> findStoresWithinBoundingBox(BoundingBox box) {
        return storeRepository.findStoresWithinBoundingBox(box.minLat(), box.maxLat(), box.minLng(), box.maxLng())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
