package infrastructure.adapter.tracking.outbound.persistence;

import application.tracking.port.outbound.CourierLocationPersistencePort;
import domain.courier.valueobject.CourierId;
import domain.shared.event.DomainEvent;
import domain.shared.publisher.DomainEventPublisher;
import domain.shared.valueobject.Distance;
import domain.tracking.entity.CourierLocation;
import infrastructure.adapter.tracking.outbound.persistence.mapper.CourierLocationMapper;
import infrastructure.adapter.tracking.outbound.persistence.repository.CourierLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CourierLocationPersistenceAdapter implements CourierLocationPersistencePort {

    private final CourierLocationRepository repository;
    private final DomainEventPublisher<DomainEvent> eventPublisher;
    private final CourierLocationMapper mapper;

    @Override
    public CourierLocation save(CourierLocation courierLocation) {
        repository.save(mapper.toJpaEntity(courierLocation));
        eventPublisher.publishAll(courierLocation.pullDomainEvents());
        return courierLocation;
    }

    @Override
    public Optional<CourierLocation> findLastByCourierId(CourierId courierId) {
        return repository.findTopByCourierIdOrderByRecordedAtDesc(courierId.getValue())
                .map(mapper::toDomain);
    }

    @Override
    public Distance sumTravelDistanceByCourierId(CourierId courierId) {
        return new Distance(repository.sumTravelDistanceByCourierId(courierId.getValue()));
    }
}
