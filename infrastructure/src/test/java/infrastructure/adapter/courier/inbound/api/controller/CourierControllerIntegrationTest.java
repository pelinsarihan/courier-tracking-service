package infrastructure.adapter.courier.inbound.api.controller;

import infrastructure.configuration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

class CourierControllerIntegrationTest extends AbstractIntegrationTest {

    @Test
    void register_Should_CreateCourier_When_ValidRequest() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(Map.of("firstName", "CourierFirstName", "lastName", "CourierLastName"));

        // when / then
        mockMvc.perform(post("/api/v1/couriers").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.firstName").value("CourierFirstName"))
                .andExpect(jsonPath("$.lastName").value("CourierLastName"));
    }

    @Test
    void getById_Should_ReturnCourier_When_CourierExists() throws Exception {
        // given
        String registerBody = objectMapper.writeValueAsString(Map.of("firstName", "CourierFirstName", "lastName", "CourierLastName"));
        String response = mockMvc.perform(post("/api/v1/couriers").contentType(APPLICATION_JSON).content(registerBody))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String id = objectMapper.readTree(response).get("id").asText();

        // when / then
        mockMvc.perform(get("/api/v1/couriers/{courierId}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.firstName").value("CourierFirstName"))
                .andExpect(jsonPath("$.lastName").value("CourierLastName"));
    }

    @Test
    void getById_Should_ReturnNotFoundError_When_CourierDoesNotExist() throws Exception {
        // given
        UUID missing = UUID.randomUUID();

        // when / then
        mockMvc.perform(get("/api/v1/couriers/{courierId}", missing))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(2000));
    }

    @Test
    void register_Should_RejectRequest_When_FirstNameIsBlank() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(Map.of("firstName", "", "lastName", "CourierLastName"));

        // when / then
        mockMvc.perform(post("/api/v1/couriers").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000));
    }
}
