package application.courier.service;

import application.shared.annotation.ApplicationService;
import application.courier.instruction.RegisterCourierInstruction;
import application.courier.port.inbound.CourierServicePort;
import application.courier.port.outbound.CourierPersistencePort;
import application.shared.exception.ApplicationException;
import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;
import domain.courier.valueobject.CourierName;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static application.shared.exception.constant.ApplicationErrorEnum.COURIER_NOT_FOUND_ERROR;

@ApplicationService
public class CourierApplicationService implements CourierServicePort {

    private final CourierPersistencePort courierPersistencePort;

    public CourierApplicationService(
            CourierPersistencePort courierPersistencePort) {
        this.courierPersistencePort = courierPersistencePort;
    }

    @Override
    @Transactional
    public UUID register(final RegisterCourierInstruction registerCourierInstruction) {
        Courier courier = Courier.register(new CourierName(registerCourierInstruction.getFirstName(),
                registerCourierInstruction.getLastName()));
        Courier saved = courierPersistencePort.save(courier);
        return saved.getId().getValue();
    }

    @Override
    @Transactional(readOnly = true)
    public Courier getById(UUID courierId) {
        return courierPersistencePort.findById(new CourierId(courierId))
                .orElseThrow(() -> new ApplicationException(COURIER_NOT_FOUND_ERROR));
    }
}
