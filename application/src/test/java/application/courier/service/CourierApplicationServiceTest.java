package application.courier.service;

import application.courier.instruction.RegisterCourierInstruction;
import application.shared.exception.ApplicationException;
import application.support.InMemoryCourierPersistencePort;
import domain.courier.entity.Courier;
import domain.courier.valueobject.CourierId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierApplicationServiceTest {

    private final InMemoryCourierPersistencePort courierPersistencePort = new InMemoryCourierPersistencePort();
    private final CourierApplicationService courierApplicationService =
            new CourierApplicationService(courierPersistencePort);

    @Test
    void register_Should_PersistCourierAndReturnId_When_ValidInstruction() {
        // given
        RegisterCourierInstruction instruction = new RegisterCourierInstruction("CourierFirstName", "CourierLastName");

        // when
        UUID id = courierApplicationService.register(instruction);

        // then
        assertThat(id).isNotNull();
        Courier saved = courierPersistencePort.findById(new CourierId(id)).orElseThrow();
        assertThat(saved.getCourierName().firstName()).isEqualTo("CourierFirstName");
        assertThat(saved.getCourierName().lastName()).isEqualTo("CourierLastName");
    }

    @Test
    void getById_Should_ReturnCourier_When_CourierExists() {
        // given
        UUID id = courierApplicationService.register(new RegisterCourierInstruction("CourierFirstName", "CourierLastName"));

        // when
        Courier courier = courierApplicationService.getById(id);

        // then
        assertThat(courier.getId().getValue()).isEqualTo(id);
    }

    @Test
    void getById_Should_ReturnNotFoundError_When_CourierDoesNotExist() {
        // given
        UUID unknownId = UUID.randomUUID();

        // when / then
        assertThatThrownBy(() -> courierApplicationService.getById(unknownId))
                .isInstanceOfSatisfying(ApplicationException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(2000));
    }
}
