package infrastructure.adapter.courier.outbound.persistence;

import application.courier.port.outbound.CourierPersistencePort;
import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;
import infrastructure.adapter.courier.outbound.persistence.mapper.CourierMapper;
import infrastructure.adapter.courier.outbound.persistence.repository.CourierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CourierPersistenceAdapter implements CourierPersistencePort {

    private final CourierRepository courierRepository;
    private final CourierMapper courierMapper;

    @Override
    public Optional<Courier> findById(CourierId courierId) {
        return courierRepository.findById(courierId.getValue())
                .map(courierMapper::toDomain);
    }

    @Override
    public Courier save(Courier courier) {
        courierRepository.save(courierMapper.toJpaEntity(courier));
        return courier;
    }
}
