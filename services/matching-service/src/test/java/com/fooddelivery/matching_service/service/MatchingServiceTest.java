package com.fooddelivery.matching_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fooddelivery.matching_service.model.Driver;
import com.fooddelivery.matching_service.repository.DriverRepository;

class MatchingServiceTest {

    private DriverRepository driverRepository;
    private MatchingService matchingService;

    @BeforeEach
    void setUp() {
        driverRepository = new DriverRepository();
        matchingService = new MatchingService(driverRepository);
        // Not calling seedDrivers() here — that's the @PostConstruct hook meant for real
        // app startup. We control the test data ourselves instead, for predictable results.
        driverRepository.save(new Driver("driver-near", 35.7595, 10.8296, true));
        driverRepository.save(new Driver("driver-far", 36.8065, 10.1815, true)); // Tunis — far away
        driverRepository.save(new Driver("driver-unavailable", 35.7600, 10.8300, false));
    }

    @Test
    void findNearestAvailableDriver_picksClosestAvailableDriver() {
        Driver nearest = matchingService.findNearestAvailableDriver(35.7595, 10.8296);

        assertNotNull(nearest);
        assertEquals("driver-near", nearest.getDriverId());
    }

    @Test
    void findNearestAvailableDriver_ignoresUnavailableDrivers() {
        // driver-unavailable sits at this exact point but isn't available,
        // so the pick should skip it in favor of driver-near
        Driver nearest = matchingService.findNearestAvailableDriver(35.7600, 10.8300);

        assertNotEquals("driver-unavailable", nearest.getDriverId());
    }

    @Test
    void findNearestAvailableDriver_returnsNullWhenNoneAvailable() {
        DriverRepository emptyRepo = new DriverRepository();
        MatchingService emptyService = new MatchingService(emptyRepo);

        assertNull(emptyService.findNearestAvailableDriver(35.76, 10.83));
    }

    @Test
    void estimateETA_isPositiveForNonZeroDistance() {
        int eta = matchingService.estimateETA(35.7595, 10.8296, 36.8065, 10.1815);

        assertTrue(eta > 0);
    }

    @Test
    void estimateETA_isZeroForSameLocation() {
        int eta = matchingService.estimateETA(35.7595, 10.8296, 35.7595, 10.8296);

        assertEquals(0, eta);
    }
}