package infrastructure.adapter.store.outbound.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "store_entry_logs",
        indexes = {@Index(name = "idx_store_entry_logs_courier_store_time", columnList = "courier_id, store_id, entry_time")})
@Builder
public class StoreEntryJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "courier_id", nullable = false)
    private UUID courierId;

    @Column(name = "store_id", nullable = false)
    private UUID storeId;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;
}
