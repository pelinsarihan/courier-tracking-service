package domain.shared.valueobject;

import domain.shared.exception.DomainException;

import java.util.Objects;

import static domain.shared.exception.constant.DomainErrorEnum.INVALID_LOCATION_COORDINATES_NOT_FINITE_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.INVALID_LOCATION_COORDINATES_OUT_OF_RANGE_ERROR;

public final class Location {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final double latitude;
    private final double longitude;

    public Location(double latitude, double longitude) {
        if (Double.isNaN(latitude) || Double.isNaN(longitude)
                || Double.isInfinite(latitude) || Double.isInfinite(longitude)) {
            throw new DomainException(INVALID_LOCATION_COORDINATES_NOT_FINITE_ERROR);
        }
        if (Math.abs(latitude) > 90.0 || Math.abs(longitude) > 180.0) {
            throw new DomainException(INVALID_LOCATION_COORDINATES_OUT_OF_RANGE_ERROR);
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    public double calculateDistance(Location other) {
        double lastLatitudeRadian = Math.toRadians(this.latitude);
        double lastLongitudeRadian = Math.toRadians(this.longitude);
        double currentLatitudeRadian = Math.toRadians(other.latitude);
        double currentLongitudeRadian = Math.toRadians(other.longitude);

        double differenceLatitude = currentLatitudeRadian - lastLatitudeRadian;
        double differenceLongitude = currentLongitudeRadian - lastLongitudeRadian;

        double a = Math.pow(Math.sin(differenceLatitude / 2), 2)
                + Math.cos(lastLatitudeRadian)
                * Math.cos(currentLatitudeRadian)
                * Math.pow(Math.sin(differenceLongitude / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Location other)) return false;
        return Double.compare(latitude, other.latitude) == 0
                && Double.compare(longitude, other.longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }
}
