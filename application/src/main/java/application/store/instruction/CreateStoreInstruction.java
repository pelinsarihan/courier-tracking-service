package application.store.instruction;

public class CreateStoreInstruction {

    private final String name;
    private final double latitude;
    private final double longitude;

    public CreateStoreInstruction(String name, double latitude, double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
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
