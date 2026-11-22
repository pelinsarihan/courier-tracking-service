package infrastructure.adapter.tracking.inbound.api.controller.response;

import domain.shared.valueobject.Distance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class CourierTotalDistanceResponse {

    private final String courierId;
    private final double distanceKm;

    public static CourierTotalDistanceResponse from(UUID courierId, Distance distance) {
        return new CourierTotalDistanceResponse(courierId.toString(), distance.kilometers());
    }
}
