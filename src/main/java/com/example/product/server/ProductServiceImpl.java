package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;
import java.util.Optional;

/**
 * gRPC service implementation for ProductService.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    /** Product ID used to test the deadline (Task 4.3). GetProduct waits 3 seconds for this ID. */
    public static final int SLOW_PRODUCT_ID = 99;

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        int id = request.getProductId();
        System.out.println("GetProduct called with id = " + id);

        // Controlled delay only for the special test ID (normal IDs are not delayed).
        if (id == SLOW_PRODUCT_ID) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        Optional<Product> product = repository.findById(id);
        if (product.isPresent()) {
            responseObserver.onNext(product.get());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Product with id " + id + " not found")
                    .asRuntimeException());
        }
    }

    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> responseObserver) {
        System.out.println("GetAvailableProducts called");

        ProductListResponse response = ProductListResponse.newBuilder()
                .addAllProducts(repository.findAvailable())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        System.out.println("StreamProducts called");

        try {
            List<Product> available = repository.findAvailable();
            for (Product product : available) {
                responseObserver.onNext(product);
                Thread.sleep(500); // small pause so streaming is visible in the client
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED
                    .withDescription("Streaming interrupted")
                    .asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Streaming failed: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}
