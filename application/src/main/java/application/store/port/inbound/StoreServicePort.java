package application.store.port.inbound;

import application.store.instruction.CreateStoreInstruction;
import application.store.instruction.UpdateStoreInstruction;
import domain.store.entity.Store;

import java.util.List;
import java.util.UUID;

public interface StoreServicePort {

    UUID create(final CreateStoreInstruction createStoreInstruction);

    void update(final UpdateStoreInstruction updateStoreInstruction);

    void delete(UUID storeId);

    Store getById(UUID storeId);

    List<Store> list();
}
