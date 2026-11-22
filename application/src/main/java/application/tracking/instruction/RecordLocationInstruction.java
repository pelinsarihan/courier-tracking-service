package application.tracking.instruction;

import java.time.LocalDateTime;
import java.util.UUID;

public class RecordLocationInstruction {

    private final UUID courierId;
    private final double latitude;
    private final double longitude;
    private final LocalDateTime recordedAt;

    public RecordLocationInstruction(UUID courierId, double latitude, double longitude, LocalDateTime recordedAt) {
        this.courierId = courierId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recordedAt = recordedAt;
    }

    public UUID getCourierId() {
        return courierId;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
