package infrastructure.adapter.store.inbound.api.controller.response;

import domain.store.entity.Store;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class StoreResponse {

    private final String storeId;
    private final String name;
    private final double latitude;
    private final double longitude;

    public static StoreResponse from(Store store) {
        return new StoreResponse(
                store.getId().getValue().toString(),
                store.getName(),
                store.getLocation().latitude(),
                store.getLocation().longitude());
    }
}
