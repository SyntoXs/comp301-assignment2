package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * Client that tests all ProductService RPCs.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    /** Same ID as ProductServiceImpl.SLOW_PRODUCT_ID: the server waits 3 seconds for it. */
    private static final int SLOW_PRODUCT_ID = 99;

    public static void main(String[] args) throws Exception {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT)
                .usePlaintext()
                .build();

        try {
            ProductServiceGrpc.ProductServiceBlockingStub stub = ProductServiceGrpc.newBlockingStub(channel);

            // Task 4.1 - Unary calls
            System.out.println("=== GetProduct ===");
            int[] ids = {1, 4, 6};
            for (int id : ids) {
                Product product = stub.getProduct(ProductRequest.newBuilder().setProductId(id).build());
                printProduct(product);
            }

            System.out.println("\n=== GetAvailableProducts ===");
            ProductListResponse response = stub.getAvailableProducts(ProductListRequest.newBuilder().build());
            for (Product product : response.getProductsList()) {
                printProduct(product);
            }

            // Task 4.2 - NOT_FOUND
            System.out.println("\n=== NOT_FOUND test ===");
            try {
                stub.getProduct(ProductRequest.newBuilder().setProductId(1000).build());
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("Got NOT_FOUND as expected: " + e.getStatus().getDescription());
                } else {
                    System.out.println("Unexpected error: " + e.getStatus());
                }
            }

            // Task 4.3 - Deadline
            System.out.println("\n=== Deadline test (2 seconds) ===");
            Product normal = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                    .getProduct(ProductRequest.newBuilder().setProductId(2).build());
            System.out.print("Normal call within deadline: ");
            printProduct(normal);

            try {
                stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(SLOW_PRODUCT_ID).build());
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("Slow call: got DEADLINE_EXCEEDED as expected");
                } else {
                    System.out.println("Unexpected error: " + e.getStatus());
                }
            }

            // Task 4.4 - Server streaming (blocking stub returns an Iterator)
            System.out.println("\n=== StreamProducts ===");
            Iterator<Product> stream = stub.streamProducts(ProductListRequest.newBuilder().build());
            while (stream.hasNext()) {
                System.out.print("Received: ");
                printProduct(stream.next());
            }
            System.out.println("Stream finished.");

            // Task 5.1 - Serialization
            System.out.println("\n=== Serialization ===");
            serializationDemo();

        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            System.out.println("\nChannel closed.");
        }
    }

    private static void serializationDemo() throws Exception {
        ProductRequest request = ProductRequest.newBuilder()
                .setProductId(150)
                .build();

        byte[] data = request.toByteArray();
        System.out.print("Serialized bytes: ");
        for (byte value : data) {
            System.out.printf("%02X ", value & 0xFF);
        }
        System.out.println();

        ProductRequest decoded = ProductRequest.parseFrom(data);
        System.out.println("Decoded productId: " + decoded.getProductId());
        System.out.println("Decoded correctly: " + (decoded.getProductId() == 150));
    }

    private static void printProduct(Product p) {
        System.out.printf("#%d %s | %s | %.2f TL | %s | available=%b | rating=%.1f%n",
                p.getProductId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getCategory(), p.getAvailable(), p.getRating());
    }
}
