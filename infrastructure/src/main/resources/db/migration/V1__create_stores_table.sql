CREATE TABLE stores
(
    id        UUID PRIMARY KEY,
    name      VARCHAR(255)     NOT NULL,
    latitude  DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL
);

-- Bounding-box prefilter for StoreSpringDataRepository.findStoresWithinBoundingBox
CREATE INDEX idx_stores_lat_lng ON stores (latitude, longitude);
