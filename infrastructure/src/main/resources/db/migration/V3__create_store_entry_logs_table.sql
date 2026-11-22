CREATE TABLE store_entry_logs
(
    id         BIGSERIAL PRIMARY KEY,
    courier_id UUID      NOT NULL,
    store_id   UUID      NOT NULL,
    entry_time TIMESTAMP NOT NULL
);

-- Supports StoreEntrySpringDataRepository.findTopByCourierIdAndStoreIdOrderByEntryTimeDesc
CREATE INDEX idx_store_entry_logs_courier_store_time
    ON store_entry_logs (courier_id, store_id, entry_time);
