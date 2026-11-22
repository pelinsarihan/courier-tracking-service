package application.tracking.port.inbound;

import application.tracking.instruction.RecordLocationInstruction;
import domain.shared.valueobject.Distance;

import java.util.UUID;

public interface CourierLocationServicePort {

    Distance getTotalTravelDistance(UUID courierId);

    void recordLocation(final RecordLocationInstruction recordLocationInstruction);
}
