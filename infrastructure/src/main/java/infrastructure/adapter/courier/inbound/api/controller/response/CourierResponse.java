package infrastructure.adapter.courier.inbound.api.controller.response;

import domain.courier.entity.Courier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class CourierResponse {

    private final String id;
    private final String firstName;
    private final String lastName;

    public static CourierResponse from(Courier courier) {
        return new CourierResponse(
                courier.getId().getValue().toString(),
                courier.getCourierName().firstName(),
                courier.getCourierName().lastName());
    }
}
