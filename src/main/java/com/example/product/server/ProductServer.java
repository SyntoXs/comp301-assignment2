package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

/** Starts the gRPC Product Service on port 9090. */
public class ProductServer {

    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        ProductRepository repository = new ProductRepository();
        ProductServiceImpl service = new ProductServiceImpl(repository);

        Server server = ServerBuilder.forPort(PORT)
                .addService(service)
                .build()
                .start();

        System.out.println("Product server started on localhost:" + PORT);

        // Stop the server cleanly when the program is closed (Ctrl+C).
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            server.shutdown();
        }));

        server.awaitTermination();
    }
}
