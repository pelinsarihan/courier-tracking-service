package infrastructure.adapter.courier.outbound.persistence.repository;

import infrastructure.adapter.courier.outbound.persistence.entity.CourierJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourierRepository extends JpaRepository<CourierJpaEntity, UUID> {
}

