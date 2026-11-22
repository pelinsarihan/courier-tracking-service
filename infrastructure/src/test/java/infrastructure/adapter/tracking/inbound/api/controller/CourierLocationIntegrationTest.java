package infrastructure.adapter.tracking.inbound.api.controller;

import infrastructure.adapter.store.outbound.persistence.repository.StoreEntryRepository;
import infrastructure.configuration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CourierLocationIntegrationTest extends AbstractIntegrationTest {

    private static final double ATASEHIR_LATITUDE = 40.9923307;
    private static final double ATASEHIR_LONGITUDE = 29.1244229;

    @Autowired
    private StoreEntryRepository storeEntryRepository;

    @Test
    void recordLocation_Should_LogStoreEntry_When_CourierIsInsideStore() throws Exception {
        // given
        UUID courierId = registerCourier();
        long recordedAt = Instant.parse("2026-01-01T10:00:00Z").toEpochMilli();
        String body = objectMapper.writeValueAsString(Map.of(
                "latitude", ATASEHIR_LATITUDE, "longitude", ATASEHIR_LONGITUDE, "recordedAt", recordedAt));

        // when
        mockMvc.perform(post("/api/v1/courier-location/{courierId}", courierId)
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isNoContent());

        // then — AFTER_COMMIT listener is synchronous, so the store entry is already persisted.
        assertThat(storeEntryRepository.findAll())
                .anyMatch(entry -> entry.getCourierId().equals(courierId));
    }

    @Test
    void getTotalTravelDistance_Should_ReturnAccumulatedDistance_When_MultipleReadingsRecorded() throws Exception {
        // given
        UUID courierId = registerCourier();
        long firstRecordedAt = Instant.parse("2026-01-01T10:00:00Z").toEpochMilli();
        recordLocation(courierId, ATASEHIR_LATITUDE, ATASEHIR_LONGITUDE, firstRecordedAt);
        // second reading at a different location, later timestamp.
        recordLocation(courierId, 41.0, 29.2, firstRecordedAt + 60_000);

        // when / then
        mockMvc.perform(get("/api/v1/courier-location/{courierId}/distance", courierId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.distanceKm").value(greaterThan(0.0)));
    }

    @Test
    void recordLocation_Should_RejectReading_When_RecordedAtNotAfterPrevious() throws Exception {
        // given
        UUID courierId = registerCourier();
        long recordedAt = Instant.parse("2026-01-01T10:00:00Z").toEpochMilli();
        recordLocation(courierId, ATASEHIR_LATITUDE, ATASEHIR_LONGITUDE, recordedAt);
        String earlierBody = objectMapper.writeValueAsString(Map.of(
                "latitude", ATASEHIR_LATITUDE, "longitude", ATASEHIR_LONGITUDE, "recordedAt", recordedAt - 60_000));

        // when / then
        mockMvc.perform(post("/api/v1/courier-location/{courierId}", courierId)
                        .contentType(APPLICATION_JSON).content(earlierBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1107));
    }

    @Test
    void recordLocation_Should_RejectReading_When_RecordedAtIsInFuture() throws Exception {
        // given
        UUID courierId = registerCourier();
        long futureRecordedAt = Instant.now().plusSeconds(3600).toEpochMilli();
        String body = objectMapper.writeValueAsString(Map.of(
                "latitude", ATASEHIR_LATITUDE, "longitude", ATASEHIR_LONGITUDE, "recordedAt", futureRecordedAt));

        // when / then
        mockMvc.perform(post("/api/v1/courier-location/{courierId}", courierId)
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(1106));
    }

    private UUID registerCourier() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("firstName", "CourierFirstName", "lastName", "CourierLastName"));
        String response = mockMvc.perform(post("/api/v1/couriers").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(objectMapper.readTree(response).get("id").asText());
    }

    private void recordLocation(UUID courierId, double latitude, double longitude, long recordedAt) throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("latitude", latitude, "longitude", longitude, "recordedAt", recordedAt));
        mockMvc.perform(post("/api/v1/courier-location/{courierId}", courierId)
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isNoContent());
    }
}
