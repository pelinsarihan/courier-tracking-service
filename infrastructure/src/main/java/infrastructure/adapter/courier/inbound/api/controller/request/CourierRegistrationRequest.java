package infrastructure.adapter.courier.inbound.api.controller.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CourierRegistrationRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;
}
