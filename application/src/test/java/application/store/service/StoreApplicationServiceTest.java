package application.store.service;

import application.shared.exception.ApplicationException;
import application.store.instruction.CreateStoreInstruction;
import application.store.instruction.UpdateStoreInstruction;
import application.support.InMemoryStorePersistencePort;
import domain.store.entity.Store;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoreApplicationServiceTest {

    private final InMemoryStorePersistencePort storePersistencePort = new InMemoryStorePersistencePort();
    private final StoreApplicationService storeApplicationService =
            new StoreApplicationService(storePersistencePort);

    @Test
    void create_Should_PersistStoreAndReturnId_When_ValidInstruction() {
        // given
        CreateStoreInstruction instruction = new CreateStoreInstruction("Atasehir", 40.99, 29.12);

        // when
        UUID id = storeApplicationService.create(instruction);

        // then
        assertThat(id).isNotNull();
        Store saved = storeApplicationService.getById(id);
        assertThat(saved.getName()).isEqualTo("Atasehir");
    }

    @Test
    void getById_Should_ReturnStore_When_StoreExists() {
        // given
        UUID id = storeApplicationService.create(new CreateStoreInstruction("Atasehir", 40.99, 29.12));

        // when
        Store store = storeApplicationService.getById(id);

        // then
        assertThat(store.getId().getValue()).isEqualTo(id);
        assertThat(store.getLocation().latitude()).isEqualTo(40.99);
        assertThat(store.getLocation().longitude()).isEqualTo(29.12);
    }

    @Test
    void getById_Should_ReturnNotFoundError_When_StoreDoesNotExist() {
        // given
        UUID unknownId = UUID.randomUUID();

        // when / then
        assertThatThrownBy(() -> storeApplicationService.getById(unknownId))
                .isInstanceOfSatisfying(ApplicationException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(2001));
    }

    @Test
    void update_Should_RenameAndRelocateStore_When_StoreExists() {
        // given
        UUID id = storeApplicationService.create(new CreateStoreInstruction("Old", 40.0, 28.0));

        // when
        storeApplicationService.update(new UpdateStoreInstruction(id, "New", 41.0, 29.0));

        // then
        Store updated = storeApplicationService.getById(id);
        assertThat(updated.getName()).isEqualTo("New");
        assertThat(updated.getLocation().latitude()).isEqualTo(41.0);
        assertThat(updated.getLocation().longitude()).isEqualTo(29.0);
    }

    @Test
    void update_Should_ReturnNotFoundError_When_StoreDoesNotExist() {
        // given
        UpdateStoreInstruction instruction = new UpdateStoreInstruction(UUID.randomUUID(), "New", 41.0, 29.0);

        // when / then
        assertThatThrownBy(() -> storeApplicationService.update(instruction))
                .isInstanceOfSatisfying(ApplicationException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(2001));
    }

    @Test
    void delete_Should_RemoveStore_When_StoreExists() {
        // given
        UUID id = storeApplicationService.create(new CreateStoreInstruction("Atasehir", 40.99, 29.12));

        // when
        storeApplicationService.delete(id);

        // then
        assertThatThrownBy(() -> storeApplicationService.getById(id))
                .isInstanceOfSatisfying(ApplicationException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(2001));
    }

    @Test
    void delete_Should_ReturnNotFoundError_When_StoreDoesNotExist() {
        // given
        UUID unknownId = UUID.randomUUID();

        // when / then
        assertThatThrownBy(() -> storeApplicationService.delete(unknownId))
                .isInstanceOfSatisfying(ApplicationException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo(2001));
    }

    @Test
    void list_Should_ReturnAllStores_When_StoresExist() {
        // given
        storeApplicationService.create(new CreateStoreInstruction("A", 40.0, 28.0));
        storeApplicationService.create(new CreateStoreInstruction("B", 41.0, 29.0));

        // when
        List<Store> stores = storeApplicationService.list();

        // then
        assertThat(stores).hasSize(2);
    }
}
