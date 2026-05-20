package com.example.ecommerce.inventory.grpc;

import com.example.ecommerce.inventory.service.InventoryDomainService;
import com.example.ecommerce.proto.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * gRPC server implementation — PRE-BUILT, do not modify.
 *
 * This class receives calls from order-service's InventoryGrpcClient (Task 1).
 * It is automatically registered on the gRPC port (9090) by grpc-server-spring-boot-starter.
 *
 * When Task 1 is correctly implemented, you will see log lines here
 * like "gRPC checkAndReserve: productId=PROD-001, quantity=2"
 * in the inventory-service terminal whenever an order is placed.
 */
@GrpcService
public class InventoryGrpcServiceImpl extends InventoryServiceGrpc.InventoryServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(InventoryGrpcServiceImpl.class);

    private final InventoryDomainService domainService;

    public InventoryGrpcServiceImpl(InventoryDomainService domainService) {
        this.domainService = domainService;
    }

    @Override
    public void checkAndReserve(CheckAndReserveRequest request,
                                StreamObserver<CheckAndReserveResponse> responseObserver) {
        log.info("gRPC checkAndReserve: productId={}, quantity={}, orderId={}",
            request.getProductId(), request.getQuantity(), request.getOrderId());

        CheckAndReserveResponse response = domainService.checkAndReserve(
            request.getProductId(),
            request.getQuantity(),
            request.getOrderId()
        );

        log.info("gRPC checkAndReserve result: success={}, reservationId={}, reason={}",
            response.getSuccess(), response.getReservationId(), response.getReason());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void releaseReservation(ReleaseReservationRequest request,
                                   StreamObserver<ReleaseReservationResponse> responseObserver) {
        log.info("gRPC releaseReservation: reservationId={}", request.getReservationId());

        ReleaseReservationResponse response = domainService.releaseReservation(
            request.getReservationId(), request.getOrderId());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getStockLevel(GetStockLevelRequest request,
                              StreamObserver<GetStockLevelResponse> responseObserver) {
        log.info("gRPC getStockLevel: productId={}", request.getProductId());

        GetStockLevelResponse response = domainService.getStockLevel(request.getProductId());
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
