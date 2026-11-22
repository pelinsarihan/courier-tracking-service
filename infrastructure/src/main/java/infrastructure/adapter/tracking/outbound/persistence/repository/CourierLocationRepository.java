package infrastructure.adapter.tracking.outbound.persistence.repository;

import infrastructure.adapter.tracking.outbound.persistence.entity.CourierLocationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CourierLocationRepository extends JpaRepository<CourierLocationJpaEntity, UUID> {

    Optional<CourierLocationJpaEntity> findTopByCourierIdOrderByRecordedAtDesc(UUID courierId);

    @Query("SELECT COALESCE(SUM(c.travelDistance), 0.0) "
            + "FROM CourierLocationJpaEntity c WHERE c.courierId = :courierId")
    double sumTravelDistanceByCourierId(@Param("courierId") UUID courierId);
}
