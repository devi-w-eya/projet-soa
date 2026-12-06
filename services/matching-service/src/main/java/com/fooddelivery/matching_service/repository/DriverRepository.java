package com.fooddelivery.matching_service.repository;

import com.fooddelivery.matching_service.model.Driver;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class DriverRepository {

    private final Map<String, Driver> drivers = new ConcurrentHashMap<>();

    public void save(Driver driver) {
        drivers.put(driver.getDriverId(), driver);
    }

    public Driver findById(String driverId) {
        return drivers.get(driverId);
    }

    public List<Driver> findAllAvailable() {
        return drivers.values().stream()
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
    }
}