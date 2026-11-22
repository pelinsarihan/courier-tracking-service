package infrastructure.adapter.store.inbound.api.controller;

import application.store.instruction.CreateStoreInstruction;
import application.store.instruction.UpdateStoreInstruction;
import application.store.port.inbound.StoreServicePort;
import domain.store.entity.Store;
import infrastructure.adapter.store.inbound.api.controller.request.CreateStoreRequest;
import infrastructure.adapter.store.inbound.api.controller.request.UpdateStoreRequest;
import infrastructure.adapter.store.inbound.api.controller.response.StoreResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreServicePort storeServicePort;

    @PostMapping
    public StoreResponse create(@RequestBody @Valid CreateStoreRequest createStoreRequest) {
        CreateStoreInstruction createStoreInstruction = new CreateStoreInstruction(createStoreRequest.getName(),
                createStoreRequest.getLatitude(), createStoreRequest.getLongitude());
        UUID id = storeServicePort.create(createStoreInstruction);
        Store store = storeServicePort.getById(id);
        return StoreResponse.from(store);
    }

    @PutMapping("/{storeId}")
    public StoreResponse update(@PathVariable UUID storeId, @RequestBody @Valid UpdateStoreRequest request) {
        UpdateStoreInstruction updateStoreInstruction = new UpdateStoreInstruction(storeId, request.getName(),
                request.getLatitude(), request.getLongitude());
        storeServicePort.update(updateStoreInstruction);
        Store store = storeServicePort.getById(storeId);
        return StoreResponse.from(store);
    }

    @DeleteMapping("/{storeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID storeId) {
        storeServicePort.delete(storeId);
    }

    @GetMapping("/{storeId}")
    public StoreResponse getById(@PathVariable UUID storeId) {
        Store store = storeServicePort.getById(storeId);
        return StoreResponse.from(store);
    }

    @GetMapping
    public List<StoreResponse> list() {
        return storeServicePort.list().stream()
                .map(StoreResponse::from)
                .toList();
    }
}
