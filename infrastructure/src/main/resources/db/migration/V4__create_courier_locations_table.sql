CREATE TABLE courier_locations
(
    id              UUID PRIMARY KEY,
    courier_id      UUID             NOT NULL,
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    travel_distance DOUBLE PRECISION NOT NULL,
    recorded_at     TIMESTAMP        NOT NULL,
    CONSTRAINT uniq_courier_recorded_at UNIQUE (courier_id, recorded_at)
);

-- Supports findTopByCourierIdOrderByRecordedAtDesc and SUM(travel_distance) by courier
CREATE INDEX idx_courier_locations_courier_recorded_at_desc
    ON courier_locations (courier_id, recorded_at);
