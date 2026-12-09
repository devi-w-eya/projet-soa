package com.fooddelivery.order_service.client;

import com.fooddelivery.matching.grpc.DriverLocation;
import com.fooddelivery.matching.grpc.Location;
import com.fooddelivery.matching.grpc.MatchRequest;
import com.fooddelivery.matching.grpc.MatchResponse;
import com.fooddelivery.matching.grpc.MatchingServiceGrpc;
import com.fooddelivery.matching.grpc.TrackRequest;
import com.fooddelivery.order_service.dto.LocationDto;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.exception.UpstreamUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.grpc.Context;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Client gRPC du service Matching (contrat : contracts/grpc/src/main/proto/matching.proto, ecrit par Person B).
 *
 * Points du contrat a connaitre :
 *  - driverId est un texte libre (ex. "driver-1"), pas un UUID ;
 *  - eta est exprime en MINUTES ;
 *  - quand aucun livreur n'est disponible, Matching repond driverId = "" et eta = -1
 *    (et non une erreur gRPC) : on le traduit en 409 NO_DRIVER_AVAILABLE ;
 *  - TrackRequest ne contient que driverId, et DriverLocation est "plat" (latitude, longitude, timestamp).
 */
@Component
public class MatchingClient {

    private static final Logger log = LoggerFactory.getLogger(MatchingClient.class);

    public record MatchResult(String driverId, int etaMinutes) {
    }

    @GrpcClient("matching")
    private MatchingServiceGrpc.MatchingServiceBlockingStub blockingStub;

    @GrpcClient("matching")
    private MatchingServiceGrpc.MatchingServiceStub asyncStub;

    @Value("${order.grpc.deadline-ms}")
    private long deadlineMs;

    @Retry(name = "matchingService", fallbackMethod = "matchFallback")
    @CircuitBreaker(name = "matchingService")
    public MatchResult matchDriver(UUID orderId, LocationDto restaurant, LocationDto delivery) {
        MatchRequest request = MatchRequest.newBuilder()
                .setOrderId(orderId.toString())
                .setRestaurantLocation(toProto(restaurant))
                .setDeliveryLocation(toProto(delivery))
                .build();
        try {
            MatchResponse r = blockingStub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS).matchDriver(request);
            if (r.getDriverId().isBlank() || r.getEta() < 0) {
                throw noDriver();
            }
            return new MatchResult(r.getDriverId(), r.getEta());
        } catch (StatusRuntimeException e) {
            throw mapStatus(e);
        }
    }

    public MatchResult matchFallback(UUID orderId, LocationDto restaurant, LocationDto delivery, Throwable t) {
        if (t instanceof ApiException api) {
            throw api;
        }
        log.warn("Matching unavailable after retries / open circuit: {}", t.toString());
        throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "MATCHING_SERVICE_UNAVAILABLE",
                "Driver matching service is temporarily unavailable");
    }

    /** Relaie le flux gRPC de positions ; renvoie une action qui annule le flux. */
    public Runnable streamDriverLocation(String driverId, Consumer<DriverLocation> onLocation,
                                         Runnable onComplete, Consumer<Throwable> onError) {
        TrackRequest request = TrackRequest.newBuilder().setDriverId(driverId).build();
        Context.CancellableContext ctx = Context.current().withCancellation();
        ctx.run(() -> asyncStub.streamDriverLocation(request, new StreamObserver<>() {
            @Override public void onNext(DriverLocation value) { onLocation.accept(value); }
            @Override public void onError(Throwable t) { onError.accept(t); }
            @Override public void onCompleted() { onComplete.run(); }
        }));
        return () -> ctx.cancel(null);
    }

    static ApiException mapStatus(StatusRuntimeException e) {
        Status.Code code = e.getStatus().getCode();
        return switch (code) {
            case NOT_FOUND -> noDriver();
            case INVALID_ARGUMENT -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_MATCH_REQUEST", "Invalid match request");
            default -> throw new UpstreamUnavailableException("gRPC call failed: " + code, e); // UNAVAILABLE, DEADLINE_EXCEEDED...
        };
    }

    private static ApiException noDriver() {
        return new ApiException(HttpStatus.CONFLICT, "NO_DRIVER_AVAILABLE", "No driver available");
    }

    private static Location toProto(LocationDto l) {
        return Location.newBuilder().setLatitude(l.latitude()).setLongitude(l.longitude()).build();
    }
}