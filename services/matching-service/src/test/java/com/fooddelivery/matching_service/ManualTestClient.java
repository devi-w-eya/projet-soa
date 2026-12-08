package com.fooddelivery.matching_service;

import java.util.Iterator;

import com.fooddelivery.matching.grpc.DriverLocation;
import com.fooddelivery.matching.grpc.MatchingServiceGrpc;
import com.fooddelivery.matching.grpc.TrackRequest;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class ManualTestClient {
    public static void main(String[] args) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        MatchingServiceGrpc.MatchingServiceBlockingStub stub = MatchingServiceGrpc.newBlockingStub(channel);

        TrackRequest request = TrackRequest.newBuilder()
                .setDriverId("driver-1")
                .build();

        System.out.println("Calling streamDriverLocation for driver-1...");
        Iterator<DriverLocation> locations = stub.streamDriverLocation(request);
        while (locations.hasNext()) {
            DriverLocation loc = locations.next();
            System.out.println("Update: " + loc.getDriverId()
                    + " -> (" + loc.getLatitude() + ", " + loc.getLongitude() + ")"
                    + " at " + loc.getTimestamp());
        }

        channel.shutdown();
        System.out.println("Stream closed.");
    }
}