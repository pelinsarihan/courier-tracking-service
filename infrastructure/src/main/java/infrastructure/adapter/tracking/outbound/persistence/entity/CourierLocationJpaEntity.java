package infrastructure.adapter.tracking.outbound.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "courier_locations",
        indexes = {@Index(name = "idx_courier_locations_courier_recorded_at_desc", columnList = "courier_id, recorded_at")},
        uniqueConstraints = {@UniqueConstraint(name = "uniq_courier_recorded_at", columnNames = {"courier_id", "recorded_at"})})
public class CourierLocationJpaEntity {

    @Id
    private UUID id;

    @Column(name = "courier_id", nullable = false)
    private UUID courierId;

    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "travel_distance", nullable = false)
    private Double travelDistance;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;
}
