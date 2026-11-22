package infrastructure.adapter.tracking.inbound.api.controller;

import application.tracking.instruction.RecordLocationInstruction;
import application.tracking.port.inbound.CourierLocationServicePort;
import domain.shared.valueobject.Distance;
import infrastructure.adapter.tracking.inbound.api.controller.request.CourierLocationRequest;
import infrastructure.adapter.tracking.inbound.api.controller.response.CourierTotalDistanceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/courier-location")
@RequiredArgsConstructor
public class CourierLocationController {

    private final CourierLocationServicePort courierLocationServicePort;

    @PostMapping("/{courierId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordLocation(@PathVariable UUID courierId, @RequestBody @Valid CourierLocationRequest request) {
        LocalDateTime recordedAt = Instant.ofEpochMilli(request.getRecordedAt())
                .atZone(ZoneId.systemDefault()).toLocalDateTime();
        RecordLocationInstruction recordLocationInstruction =
                new RecordLocationInstruction(courierId, request.getLatitude(), request.getLongitude(), recordedAt);
        courierLocationServicePort.recordLocation(recordLocationInstruction);
    }

    @GetMapping("/{courierId}/distance")
    public CourierTotalDistanceResponse getTotalTravelDistance(@PathVariable UUID courierId) {
        Distance distance = courierLocationServicePort.getTotalTravelDistance(courierId);
        return CourierTotalDistanceResponse.from(courierId, distance);
    }
}
