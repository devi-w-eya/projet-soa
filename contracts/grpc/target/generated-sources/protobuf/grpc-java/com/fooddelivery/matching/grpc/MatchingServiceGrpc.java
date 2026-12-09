package com.fooddelivery.matching.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.65.1)",
    comments = "Source: matching.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class MatchingServiceGrpc {

  private MatchingServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "fooddelivery.matching.MatchingService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.MatchRequest,
      com.fooddelivery.matching.grpc.MatchResponse> getMatchDriverMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "matchDriver",
      requestType = com.fooddelivery.matching.grpc.MatchRequest.class,
      responseType = com.fooddelivery.matching.grpc.MatchResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.MatchRequest,
      com.fooddelivery.matching.grpc.MatchResponse> getMatchDriverMethod() {
    io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.MatchRequest, com.fooddelivery.matching.grpc.MatchResponse> getMatchDriverMethod;
    if ((getMatchDriverMethod = MatchingServiceGrpc.getMatchDriverMethod) == null) {
      synchronized (MatchingServiceGrpc.class) {
        if ((getMatchDriverMethod = MatchingServiceGrpc.getMatchDriverMethod) == null) {
          MatchingServiceGrpc.getMatchDriverMethod = getMatchDriverMethod =
              io.grpc.MethodDescriptor.<com.fooddelivery.matching.grpc.MatchRequest, com.fooddelivery.matching.grpc.MatchResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "matchDriver"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.fooddelivery.matching.grpc.MatchRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.fooddelivery.matching.grpc.MatchResponse.getDefaultInstance()))
              .setSchemaDescriptor(new MatchingServiceMethodDescriptorSupplier("matchDriver"))
              .build();
        }
      }
    }
    return getMatchDriverMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.MatchRequest,
      com.fooddelivery.matching.grpc.MatchResponse> getComputeETAMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "computeETA",
      requestType = com.fooddelivery.matching.grpc.MatchRequest.class,
      responseType = com.fooddelivery.matching.grpc.MatchResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.MatchRequest,
      com.fooddelivery.matching.grpc.MatchResponse> getComputeETAMethod() {
    io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.MatchRequest, com.fooddelivery.matching.grpc.MatchResponse> getComputeETAMethod;
    if ((getComputeETAMethod = MatchingServiceGrpc.getComputeETAMethod) == null) {
      synchronized (MatchingServiceGrpc.class) {
        if ((getComputeETAMethod = MatchingServiceGrpc.getComputeETAMethod) == null) {
          MatchingServiceGrpc.getComputeETAMethod = getComputeETAMethod =
              io.grpc.MethodDescriptor.<com.fooddelivery.matching.grpc.MatchRequest, com.fooddelivery.matching.grpc.MatchResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "computeETA"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.fooddelivery.matching.grpc.MatchRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.fooddelivery.matching.grpc.MatchResponse.getDefaultInstance()))
              .setSchemaDescriptor(new MatchingServiceMethodDescriptorSupplier("computeETA"))
              .build();
        }
      }
    }
    return getComputeETAMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.TrackRequest,
      com.fooddelivery.matching.grpc.DriverLocation> getStreamDriverLocationMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "streamDriverLocation",
      requestType = com.fooddelivery.matching.grpc.TrackRequest.class,
      responseType = com.fooddelivery.matching.grpc.DriverLocation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
  public static io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.TrackRequest,
      com.fooddelivery.matching.grpc.DriverLocation> getStreamDriverLocationMethod() {
    io.grpc.MethodDescriptor<com.fooddelivery.matching.grpc.TrackRequest, com.fooddelivery.matching.grpc.DriverLocation> getStreamDriverLocationMethod;
    if ((getStreamDriverLocationMethod = MatchingServiceGrpc.getStreamDriverLocationMethod) == null) {
      synchronized (MatchingServiceGrpc.class) {
        if ((getStreamDriverLocationMethod = MatchingServiceGrpc.getStreamDriverLocationMethod) == null) {
          MatchingServiceGrpc.getStreamDriverLocationMethod = getStreamDriverLocationMethod =
              io.grpc.MethodDescriptor.<com.fooddelivery.matching.grpc.TrackRequest, com.fooddelivery.matching.grpc.DriverLocation>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "streamDriverLocation"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.fooddelivery.matching.grpc.TrackRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.fooddelivery.matching.grpc.DriverLocation.getDefaultInstance()))
              .setSchemaDescriptor(new MatchingServiceMethodDescriptorSupplier("streamDriverLocation"))
              .build();
        }
      }
    }
    return getStreamDriverLocationMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static MatchingServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<MatchingServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<MatchingServiceStub>() {
        @java.lang.Override
        public MatchingServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new MatchingServiceStub(channel, callOptions);
        }
      };
    return MatchingServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static MatchingServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<MatchingServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<MatchingServiceBlockingStub>() {
        @java.lang.Override
        public MatchingServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new MatchingServiceBlockingStub(channel, callOptions);
        }
      };
    return MatchingServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static MatchingServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<MatchingServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<MatchingServiceFutureStub>() {
        @java.lang.Override
        public MatchingServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new MatchingServiceFutureStub(channel, callOptions);
        }
      };
    return MatchingServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void matchDriver(com.fooddelivery.matching.grpc.MatchRequest request,
        io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.MatchResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getMatchDriverMethod(), responseObserver);
    }

    /**
     */
    default void computeETA(com.fooddelivery.matching.grpc.MatchRequest request,
        io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.MatchResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getComputeETAMethod(), responseObserver);
    }

    /**
     */
    default void streamDriverLocation(com.fooddelivery.matching.grpc.TrackRequest request,
        io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.DriverLocation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getStreamDriverLocationMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service MatchingService.
   */
  public static abstract class MatchingServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return MatchingServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service MatchingService.
   */
  public static final class MatchingServiceStub
      extends io.grpc.stub.AbstractAsyncStub<MatchingServiceStub> {
    private MatchingServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected MatchingServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new MatchingServiceStub(channel, callOptions);
    }

    /**
     */
    public void matchDriver(com.fooddelivery.matching.grpc.MatchRequest request,
        io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.MatchResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMatchDriverMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void computeETA(com.fooddelivery.matching.grpc.MatchRequest request,
        io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.MatchResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getComputeETAMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void streamDriverLocation(com.fooddelivery.matching.grpc.TrackRequest request,
        io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.DriverLocation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncServerStreamingCall(
          getChannel().newCall(getStreamDriverLocationMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service MatchingService.
   */
  public static final class MatchingServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<MatchingServiceBlockingStub> {
    private MatchingServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected MatchingServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new MatchingServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.fooddelivery.matching.grpc.MatchResponse matchDriver(com.fooddelivery.matching.grpc.MatchRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMatchDriverMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.fooddelivery.matching.grpc.MatchResponse computeETA(com.fooddelivery.matching.grpc.MatchRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getComputeETAMethod(), getCallOptions(), request);
    }

    /**
     */
    public java.util.Iterator<com.fooddelivery.matching.grpc.DriverLocation> streamDriverLocation(
        com.fooddelivery.matching.grpc.TrackRequest request) {
      return io.grpc.stub.ClientCalls.blockingServerStreamingCall(
          getChannel(), getStreamDriverLocationMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service MatchingService.
   */
  public static final class MatchingServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<MatchingServiceFutureStub> {
    private MatchingServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected MatchingServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new MatchingServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.fooddelivery.matching.grpc.MatchResponse> matchDriver(
        com.fooddelivery.matching.grpc.MatchRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMatchDriverMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.fooddelivery.matching.grpc.MatchResponse> computeETA(
        com.fooddelivery.matching.grpc.MatchRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getComputeETAMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_MATCH_DRIVER = 0;
  private static final int METHODID_COMPUTE_ETA = 1;
  private static final int METHODID_STREAM_DRIVER_LOCATION = 2;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_MATCH_DRIVER:
          serviceImpl.matchDriver((com.fooddelivery.matching.grpc.MatchRequest) request,
              (io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.MatchResponse>) responseObserver);
          break;
        case METHODID_COMPUTE_ETA:
          serviceImpl.computeETA((com.fooddelivery.matching.grpc.MatchRequest) request,
              (io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.MatchResponse>) responseObserver);
          break;
        case METHODID_STREAM_DRIVER_LOCATION:
          serviceImpl.streamDriverLocation((com.fooddelivery.matching.grpc.TrackRequest) request,
              (io.grpc.stub.StreamObserver<com.fooddelivery.matching.grpc.DriverLocation>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getMatchDriverMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.fooddelivery.matching.grpc.MatchRequest,
              com.fooddelivery.matching.grpc.MatchResponse>(
                service, METHODID_MATCH_DRIVER)))
        .addMethod(
          getComputeETAMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.fooddelivery.matching.grpc.MatchRequest,
              com.fooddelivery.matching.grpc.MatchResponse>(
                service, METHODID_COMPUTE_ETA)))
        .addMethod(
          getStreamDriverLocationMethod(),
          io.grpc.stub.ServerCalls.asyncServerStreamingCall(
            new MethodHandlers<
              com.fooddelivery.matching.grpc.TrackRequest,
              com.fooddelivery.matching.grpc.DriverLocation>(
                service, METHODID_STREAM_DRIVER_LOCATION)))
        .build();
  }

  private static abstract class MatchingServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    MatchingServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.fooddelivery.matching.grpc.Matching.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("MatchingService");
    }
  }

  private static final class MatchingServiceFileDescriptorSupplier
      extends MatchingServiceBaseDescriptorSupplier {
    MatchingServiceFileDescriptorSupplier() {}
  }

  private static final class MatchingServiceMethodDescriptorSupplier
      extends MatchingServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    MatchingServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (MatchingServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new MatchingServiceFileDescriptorSupplier())
              .addMethod(getMatchDriverMethod())
              .addMethod(getComputeETAMethod())
              .addMethod(getStreamDriverLocationMethod())
              .build();
        }
      }
    }
    return result;
  }
}
