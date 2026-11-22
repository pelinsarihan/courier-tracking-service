package application.support;

import application.courier.instruction.RegisterCourierInstruction;
import application.courier.port.inbound.CourierServicePort;
import application.shared.exception.ApplicationException;
import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierName;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static application.shared.exception.constant.ApplicationErrorEnum.COURIER_NOT_FOUND_ERROR;

public class FakeCourierServicePort implements CourierServicePort {

    private final Map<UUID, Courier> couriers = new HashMap<>();

    public void preload(Courier courier) {
        couriers.put(courier.getId().getValue(), courier);
    }

    @Override
    public UUID register(RegisterCourierInstruction registerCourierInstruction) {
        Courier courier = Courier.register(new CourierName(
                registerCourierInstruction.getFirstName(),
                registerCourierInstruction.getLastName()));
        couriers.put(courier.getId().getValue(), courier);
        return courier.getId().getValue();
    }

    @Override
    public Courier getById(UUID courierId) {
        Courier courier = couriers.get(courierId);
        if (courier == null) {
            throw new ApplicationException(COURIER_NOT_FOUND_ERROR);
        }
        return courier;
    }
}
