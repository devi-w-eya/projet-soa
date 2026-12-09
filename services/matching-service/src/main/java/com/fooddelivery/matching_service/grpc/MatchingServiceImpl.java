package com.fooddelivery.matching_service.grpc;

import com.fooddelivery.matching.grpc.*;
import com.fooddelivery.matching_service.model.Driver;
import com.fooddelivery.matching_service.service.MatchingService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.Instant;

@GrpcService
public class MatchingServiceImpl extends MatchingServiceGrpc.MatchingServiceImplBase {

    private final MatchingService matchingService;

    public MatchingServiceImpl(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @Override
    public void matchDriver(MatchRequest request, StreamObserver<MatchResponse> responseObserver) {
        Location pickup = request.getRestaurantLocation();
        Driver driver = matchingService.findNearestAvailableDriver(pickup.getLatitude(), pickup.getLongitude());

        MatchResponse response = (driver == null)
                ? MatchResponse.newBuilder().setDriverId("").setEta(-1).build()
                : MatchResponse.newBuilder()
                    .setDriverId(driver.getDriverId())
                    .setEta(matchingService.estimateETA(
                        pickup.getLatitude(), pickup.getLongitude(),
                        request.getDeliveryLocation().getLatitude(), request.getDeliveryLocation().getLongitude()))
                    .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void computeETA(MatchRequest request, StreamObserver<MatchResponse> responseObserver) {
        Location pickup = request.getRestaurantLocation();
        Location dropoff = request.getDeliveryLocation();
        int eta = matchingService.estimateETA(
                pickup.getLatitude(), pickup.getLongitude(),
                dropoff.getLatitude(), dropoff.getLongitude());

        responseObserver.onNext(MatchResponse.newBuilder().setDriverId("").setEta(eta).build());
        responseObserver.onCompleted();
    }


    @Override
public void streamDriverLocation(TrackRequest request, StreamObserver<DriverLocation> responseObserver) {
    Driver driver = matchingService.getDriver(request.getDriverId());
    if (driver == null) {
        responseObserver.onCompleted();
        return;
    }

    try {
        for (int i = 0; i < 10; i++) {
            matchingService.simulateMovement(driver);

            DriverLocation location = DriverLocation.newBuilder()
                    .setDriverId(driver.getDriverId())
                    .setLatitude(driver.getLatitude())
                    .setLongitude(driver.getLongitude())
                    .setTimestamp(Instant.now().toString())
                    .build();

            responseObserver.onNext(location);
            Thread.sleep(2000); // 2 seconds between updates
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    } finally {
        responseObserver.onCompleted();
    }
}
}