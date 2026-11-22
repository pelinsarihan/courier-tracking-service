package application.support;

import application.tracking.port.outbound.CourierLocationPersistencePort;
import domain.courier.valueobject.CourierId;
import domain.shared.valueobject.Distance;
import domain.tracking.entity.CourierLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class InMemoryCourierLocationPersistencePort implements CourierLocationPersistencePort {

    private final List<CourierLocation> readings = new ArrayList<>();

    @Override
    public CourierLocation save(CourierLocation courierLocation) {
        readings.add(courierLocation);
        return courierLocation;
    }

    @Override
    public Optional<CourierLocation> findLastByCourierId(CourierId courierId) {
        return readings.stream()
                .filter(reading -> reading.getCourierId().getValue().equals(courierId.getValue()))
                .max(Comparator.comparing(CourierLocation::getRecordedAt));
    }

    @Override
    public Distance sumTravelDistanceByCourierId(CourierId courierId) {
        double sum = readings.stream()
                .filter(reading -> reading.getCourierId().getValue().equals(courierId.getValue()))
                .mapToDouble(reading -> reading.getTravelDistance().kilometers())
                .sum();
        return new Distance(sum);
    }
}
