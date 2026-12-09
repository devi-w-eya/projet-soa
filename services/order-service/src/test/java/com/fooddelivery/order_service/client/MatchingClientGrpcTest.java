package com.fooddelivery.order_service.client;

import com.fooddelivery.matching.grpc.MatchRequest;
import com.fooddelivery.matching.grpc.MatchResponse;
import com.fooddelivery.matching.grpc.MatchingServiceGrpc;
import com.fooddelivery.order_service.dto.LocationDto;
import com.fooddelivery.order_service.exception.ApiException;
import com.fooddelivery.order_service.exception.UpstreamUnavailableException;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
class MatchingClientGrpcTest {

    private Server server;
    private ManagedChannel channel;

    @AfterEach
    void tearDown() {
        if (channel != null) channel.shutdownNow();
        if (server != null) server.shutdownNow();
    }

    private MatchingClient clientAgainst(MatchingServiceGrpc.MatchingServiceImplBase impl, long deadlineMs) throws Exception {
        String name = "matching-" + UUID.randomUUID();
        server = InProcessServerBuilder.forName(name).addService(impl).build().start();
        channel = InProcessChannelBuilder.forName(name).build();
        MatchingClient client = new MatchingClient();
        ReflectionTestUtils.setField(client, "blockingStub", MatchingServiceGrpc.newBlockingStub(channel));
        ReflectionTestUtils.setField(client, "deadlineMs", deadlineMs);
        return client;
    }

    private static final LocationDto LOC = new LocationDto(35.78, 10.83);

    @Test
    void matchDriverReturnsDriverAndEta() throws Exception {
        UUID driver = UUID.randomUUID();
        MatchingClient client = clientAgainst(new MatchingServiceGrpc.MatchingServiceImplBase() {
            @Override
            public void matchDriver(MatchRequest r, StreamObserver<MatchResponse> out) {
                out.onNext(MatchResponse.newBuilder().setDriverId(driver.toString()).setEta(420).build());
                out.onCompleted();
            }
        }, 1000);

        MatchingClient.MatchResult result = client.matchDriver(UUID.randomUUID(), LOC, LOC);

        assertEquals(driver.toString(), result.driverId());
        assertEquals(420, result.etaMinutes());
    }

    @Test
    void notFoundIsMappedToNoDriverAvailable409() throws Exception {
        MatchingClient client = clientAgainst(failingWith(Status.NOT_FOUND), 1000);

        ApiException e = assertThrows(ApiException.class, () -> client.matchDriver(UUID.randomUUID(), LOC, LOC));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        assertEquals("NO_DRIVER_AVAILABLE", e.getCode());
    }

    @Test
    void invalidArgumentIsMappedTo400() throws Exception {
        MatchingClient client = clientAgainst(failingWith(Status.INVALID_ARGUMENT), 1000);

        ApiException e = assertThrows(ApiException.class, () -> client.matchDriver(UUID.randomUUID(), LOC, LOC));
        assertEquals("INVALID_MATCH_REQUEST", e.getCode());
    }

    @Test
    void unavailableIsATechnicalFailure() throws Exception {
        MatchingClient client = clientAgainst(failingWith(Status.UNAVAILABLE), 1000);

        assertThrows(UpstreamUnavailableException.class, () -> client.matchDriver(UUID.randomUUID(), LOC, LOC));
    }

    @Test
    void slowServerTriggersTheClientDeadline() throws Exception {
        MatchingClient client = clientAgainst(new MatchingServiceGrpc.MatchingServiceImplBase() {
            @Override
            public void matchDriver(MatchRequest r, StreamObserver<MatchResponse> out) {
                try { Thread.sleep(600); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
                out.onNext(MatchResponse.getDefaultInstance());
                out.onCompleted();
            }
        }, 100);

        assertThrows(UpstreamUnavailableException.class, () -> client.matchDriver(UUID.randomUUID(), LOC, LOC));
    }

    @Test
    void fallbackTurnsTechnicalFailureInto503ButKeepsBusinessErrors() {
        MatchingClient client = new MatchingClient();

        ApiException unavailable = assertThrows(ApiException.class,
                () -> client.matchFallback(UUID.randomUUID(), LOC, LOC, new RuntimeException("circuit open")));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, unavailable.getStatus());
        assertEquals("MATCHING_SERVICE_UNAVAILABLE", unavailable.getCode());

        ApiException business = new ApiException(HttpStatus.CONFLICT, "NO_DRIVER_AVAILABLE", "x");
        assertSame(business, assertThrows(ApiException.class,
                () -> client.matchFallback(UUID.randomUUID(), LOC, LOC, business)));
    }

    private static MatchingServiceGrpc.MatchingServiceImplBase failingWith(Status status) {
        return new MatchingServiceGrpc.MatchingServiceImplBase() {
            @Override
            public void matchDriver(MatchRequest r, StreamObserver<MatchResponse> out) {
                out.onError(status.asRuntimeException());
            }
        };
    }
}