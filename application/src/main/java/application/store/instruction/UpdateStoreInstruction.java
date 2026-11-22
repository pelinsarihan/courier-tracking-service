package application.store.instruction;

import java.util.UUID;

public class UpdateStoreInstruction {

    private final UUID id;
    private final String name;
    private final double latitude;
    private final double longitude;

    public UpdateStoreInstruction(UUID id, String name, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
