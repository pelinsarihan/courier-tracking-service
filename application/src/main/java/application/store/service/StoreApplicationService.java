package application.store.service;

import application.shared.annotation.ApplicationService;
import application.shared.exception.ApplicationException;
import application.store.instruction.CreateStoreInstruction;
import application.store.instruction.UpdateStoreInstruction;
import application.store.port.inbound.StoreServicePort;
import application.store.port.outbound.StorePersistencePort;
import domain.shared.valueobject.Location;
import domain.store.entity.Store;
import domain.store.valueobject.StoreId;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static application.shared.exception.constant.ApplicationErrorEnum.STORE_NOT_FOUND_ERROR;

@ApplicationService
public class StoreApplicationService implements StoreServicePort {

    private final StorePersistencePort storePersistencePort;

    public StoreApplicationService(StorePersistencePort storePersistencePort) {
        this.storePersistencePort = storePersistencePort;
    }

    @Override
    @Transactional
    public UUID create(final CreateStoreInstruction createStoreInstruction) {
        Store store = Store.create(createStoreInstruction.getName(),
                new Location(createStoreInstruction.getLatitude(), createStoreInstruction.getLongitude()));
        Store saved = storePersistencePort.save(store);
        return saved.getId().getValue();
    }

    @Override
    @Transactional
    public void update(final UpdateStoreInstruction updateStoreInstruction) {
        UUID storeId = updateStoreInstruction.getId();
        Store store = storePersistencePort.findById(new StoreId(storeId))
                .orElseThrow(() -> new ApplicationException(STORE_NOT_FOUND_ERROR));
        store.rename(updateStoreInstruction.getName());
        store.relocate(new Location(updateStoreInstruction.getLatitude(), updateStoreInstruction.getLongitude()));
        storePersistencePort.save(store);
    }

    @Override
    @Transactional
    public void delete(UUID storeId) {
        StoreId id = new StoreId(storeId);
        if (storePersistencePort.findById(id).isEmpty()) {
            throw new ApplicationException(STORE_NOT_FOUND_ERROR);
        }
        storePersistencePort.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Store getById(UUID storeId) {
        return storePersistencePort.findById(new StoreId(storeId))
                .orElseThrow(() -> new ApplicationException(STORE_NOT_FOUND_ERROR));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Store> list() {
        return storePersistencePort.findAll();
    }

}
