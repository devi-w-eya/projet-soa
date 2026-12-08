package com.fooddelivery.matching_service.service;

import com.fooddelivery.matching_service.model.Driver;
import com.fooddelivery.matching_service.repository.DriverRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchingService {

    private final DriverRepository driverRepository;

    public MatchingService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @PostConstruct
    public void seedDrivers() {
        driverRepository.save(new Driver("driver-1", 35.7595, 10.8296, true));
        driverRepository.save(new Driver("driver-2", 35.7700, 10.8100, true));
        driverRepository.save(new Driver("driver-3", 35.7500, 10.8400, false));
    }

    public Driver findNearestAvailableDriver(double pickupLat, double pickupLng) {
        List<Driver> available = driverRepository.findAllAvailable();
        if (available.isEmpty()) return null;

        Driver nearest = available.get(0);
        double nearestDist = distance(pickupLat, pickupLng, nearest.getLatitude(), nearest.getLongitude());
        for (Driver d : available) {
            double dist = distance(pickupLat, pickupLng, d.getLatitude(), d.getLongitude());
            if (dist < nearestDist) {
                nearest = d;
                nearestDist = dist;
            }
        }
        return nearest;
    }

    public int estimateETA(double fromLat, double fromLng, double toLat, double toLng) {
        double distanceKm = distance(fromLat, fromLng, toLat, toLng);
        double avgSpeedKmh = 30.0;
        return (int) Math.ceil((distanceKm / avgSpeedKmh) * 60); // minutes
    }

    public Driver getDriver(String driverId) {
        return driverRepository.findById(driverId);
    }

    private double distance(double lat1, double lon1, double lat2, double lon2) {
        double dx = lat1 - lat2, dy = lon1 - lon2;
        return Math.sqrt(dx * dx + dy * dy) * 111; // rough km conversion
    }
    public void simulateMovement(Driver driver) {
    double deltaLat = (Math.random() - 0.5) * 0.001;
    double deltaLng = (Math.random() - 0.5) * 0.001;
    driver.setLatitude(driver.getLatitude() + deltaLat);
    driver.setLongitude(driver.getLongitude() + deltaLng);
}
}