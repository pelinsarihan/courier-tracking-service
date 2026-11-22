package infrastructure.adapter.store.inbound.api.controller;

import infrastructure.configuration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StoreControllerIntegrationTest extends AbstractIntegrationTest {

    @Test
    void create_Should_CreateStore_When_ValidRequest() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(
                Map.of("name", "Test Store", "latitude", 40.9, "longitude", 29.1));

        // when / then
        mockMvc.perform(post("/api/v1/stores").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storeId").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Test Store"))
                .andExpect(jsonPath("$.latitude").value(40.9))
                .andExpect(jsonPath("$.longitude").value(29.1));
    }

    @Test
    void list_Should_ReturnSeededStores_When_StoresExist() throws Exception {
        // given
        // Flyway V5 seeds 5 stores, incl. "Atasehir Store".

        // when / then
        mockMvc.perform(get("/api/v1/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$[?(@.name == 'Atasehir Store')]").isNotEmpty());
    }

    @Test
    void getById_Should_ReturnStore_When_StoreExists() throws Exception {
        // given
        String id = createStore("Lookup Store", 41.1, 29.3);

        // when / then
        mockMvc.perform(get("/api/v1/stores/{storeId}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storeId").value(id))
                .andExpect(jsonPath("$.name").value("Lookup Store"))
                .andExpect(jsonPath("$.latitude").value(41.1))
                .andExpect(jsonPath("$.longitude").value(29.3));
    }

    @Test
    void getById_Should_ReturnNotFoundError_When_StoreDoesNotExist() throws Exception {
        // given
        UUID missing = UUID.randomUUID();

        // when / then
        mockMvc.perform(get("/api/v1/stores/{storeId}", missing))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(2001));
    }

    @Test
    void update_Should_ChangeNameAndLocation_When_ValidRequest() throws Exception {
        // given
        String id = createStore("Original Store", 40.5, 29.0);
        String updateBody = objectMapper.writeValueAsString(
                Map.of("name", "Renamed", "latitude", 41.0, "longitude", 29.2));

        // when
        mockMvc.perform(put("/api/v1/stores/{storeId}", id).contentType(APPLICATION_JSON).content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renamed"))
                .andExpect(jsonPath("$.latitude").value(41.0))
                .andExpect(jsonPath("$.longitude").value(29.2));

        // then
        mockMvc.perform(get("/api/v1/stores/{storeId}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renamed"))
                .andExpect(jsonPath("$.latitude").value(41.0))
                .andExpect(jsonPath("$.longitude").value(29.2));
    }

    @Test
    void delete_Should_RemoveStore_When_StoreExists() throws Exception {
        // given
        String id = createStore("Doomed Store", 40.2, 28.9);

        // when
        mockMvc.perform(delete("/api/v1/stores/{storeId}", id))
                .andExpect(status().isNoContent());

        // then
        mockMvc.perform(get("/api/v1/stores/{storeId}", id))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(2001));
    }

    private String createStore(String name, double latitude, double longitude) throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("name", name, "latitude", latitude, "longitude", longitude));
        String response = mockMvc.perform(post("/api/v1/stores").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("storeId").asText();
    }
}
