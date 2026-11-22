package application.courier.port.inbound;

import application.courier.instruction.RegisterCourierInstruction;
import domain.courier.entity.Courier;

import java.util.UUID;

public interface CourierServicePort {

    UUID register(final RegisterCourierInstruction registerCourierInstruction);

    Courier getById(UUID courierId);
}
