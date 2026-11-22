package infrastructure.adapter.courier.inbound.api.controller;

import application.courier.instruction.RegisterCourierInstruction;
import application.courier.port.inbound.CourierServicePort;
import domain.courier.entity.Courier;
import infrastructure.adapter.courier.inbound.api.controller.request.CourierRegistrationRequest;
import infrastructure.adapter.courier.inbound.api.controller.response.CourierResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/couriers")
@RequiredArgsConstructor
public class CourierController {

    private final CourierServicePort courierServicePort;

    @PostMapping
    public CourierResponse register(@RequestBody @Valid CourierRegistrationRequest request) {
        RegisterCourierInstruction registerCourierInstruction =
                new RegisterCourierInstruction(request.getFirstName(), request.getLastName());
        UUID id = courierServicePort.register(registerCourierInstruction);
        Courier courier = courierServicePort.getById(id);
        return CourierResponse.from(courier);
    }

    @GetMapping("/{courierId}")
    public CourierResponse getById(@PathVariable UUID courierId) {
        Courier courier = courierServicePort.getById(courierId);
        return CourierResponse.from(courier);
    }
}
