package domain.shared.valueobject;

import domain.shared.exception.DomainException;

import java.util.Objects;

import static domain.shared.exception.constant.DomainErrorEnum.INVALID_BOUNDING_BOX_BOUNDS_INVERTED_ERROR;
import static domain.shared.exception.constant.DomainErrorEnum.INVALID_BOUNDING_BOX_BOUNDS_NOT_FINITE_ERROR;

public final class BoundingBox {

    private static final double KM_PER_LATITUDE_DEGREE = 111.32;
    private static final double BOUNDING_BOX_PADDING = 1.1;

    private final double minLat;
    private final double maxLat;
    private final double minLng;
    private final double maxLng;

    public BoundingBox(double minLat, double maxLat, double minLng, double maxLng) {
        if (Double.isNaN(minLat) || Double.isNaN(maxLat) || Double.isNaN(minLng) || Double.isNaN(maxLng)
                || Double.isInfinite(minLat) || Double.isInfinite(maxLat)
                || Double.isInfinite(minLng) || Double.isInfinite(maxLng)) {
            throw new DomainException(INVALID_BOUNDING_BOX_BOUNDS_NOT_FINITE_ERROR);
        }
        if (minLat > maxLat || minLng > maxLng) {
            throw new DomainException(INVALID_BOUNDING_BOX_BOUNDS_INVERTED_ERROR);
        }
        this.minLat = minLat;
        this.maxLat = maxLat;
        this.minLng = minLng;
        this.maxLng = maxLng;
    }

    public BoundingBox(Location center, double radiusKm) {
        double latDelta = (radiusKm / KM_PER_LATITUDE_DEGREE) * BOUNDING_BOX_PADDING;
        double cosLat = Math.max(Math.cos(Math.toRadians(center.latitude())), 1e-6);
        double lngDelta = (radiusKm / (KM_PER_LATITUDE_DEGREE * cosLat)) * BOUNDING_BOX_PADDING;
        this(
                center.latitude() - latDelta,
                center.latitude() + latDelta,
                center.longitude() - lngDelta,
                center.longitude() + lngDelta);
    }

    public double minLat() {
        return minLat;
    }

    public double maxLat() {
        return maxLat;
    }

    public double minLng() {
        return minLng;
    }

    public double maxLng() {
        return maxLng;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BoundingBox other)) return false;
        return Double.compare(minLat, other.minLat) == 0
                && Double.compare(maxLat, other.maxLat) == 0
                && Double.compare(minLng, other.minLng) == 0
                && Double.compare(maxLng, other.maxLng) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minLat, maxLat, minLng, maxLng);
    }
}
