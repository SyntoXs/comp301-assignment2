# COMP301 – gRPC Product Service

## Submission info

- **Course / assignment:** COMP301 Software Architectures – Building a gRPC-Based Product Service
- **Student name(s):** Murat Eren YUR
- **Student number(s):** 20232905046
- **Prerequisites:** JDK 21+, Maven 3.9.x
- **Build:** `mvn clean compile`
- **Server:** `mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"` (listens on `localhost:9090`)
- **Client:** `mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"` (connects to `localhost:9090`)
- **Incomplete features:** none

### Deadline test

`GetProduct` waits 3 seconds only when the product ID is `99` (`ProductServiceImpl.SLOW_PRODUCT_ID`).
The client calls it with a 2-second deadline and gets `DEADLINE_EXCEEDED`. All other IDs answer immediately.

### Serialization output (Task 5.1)

```
=== Serialization ===
Serialized bytes: 08 96 01
Decoded productId: 150
Decoded correctly: true
```

### Schema evolution (Task 5.2)

`float rating = 7;` was added to `Product` (next unused field number). Every sample product has a rating and the client prints it.

This repository contains my completed solution for the COMP301 gRPC / Protocol Buffers laboratory.

## Technology baseline

- Java 21
- Maven 3.9.x (or a compatible later Maven 3.x release)
- gRPC Java `1.86.0`
- Protocol Buffers Java / `protoc` `3.25.9`
- `protobuf-maven-plugin` `0.6.1`
- `os-maven-plugin` `1.7.1`

The gRPC and Protobuf versions are pinned in `pom.xml` so all students build against the same dependency set. The gRPC version and Maven code-generation configuration follow the gRPC Java project's published Maven example. See the official references linked below.

## Before you start

1. Install a JDK 21 distribution.
2. Install Maven 3.9.x and check `java -version` and `mvn -version`.
3. Open this directory as a Maven project in IntelliJ IDEA or another Java IDE.
4. Read the assignment handout.

## Implementation order

1. Complete `src/main/proto/product.proto`.
   - Declare `syntax = "proto3"`.
   - Choose the protobuf package and Java package options. Use `com.example.product` as the Java package so the provided source skeletons match.
   - Enable separate Java files for generated messages.
   - Define `Product`, `ProductRequest`, `ProductListRequest` and `ProductListResponse`.
   - Define `ProductService` with `GetProduct`, `GetAvailableProducts` and server-streaming `StreamProducts`.
   - Choose appropriate field types and unique field numbers based on the handout.
2. Implement `ProductRepository`.
3. Update `ProductServiceImpl` to extend the generated service base class and implement all RPC methods.
4. Implement `ProductServer` on port `9090`.
5. Implement `ProductClient` and test all required calls.
6. Complete serialization and schema-evolution tasks from the handout.

## Build and generate Java sources

After completing the `.proto` contract, run:

```bash
mvn clean compile
```

The Maven lifecycle runs the Protobuf compiler and gRPC Java code generator. Generated files are placed under `target/generated-sources/`; do not edit or commit them. If you change the `.proto` contract, rerun `mvn clean compile`.

## Run the application

Open two terminals in the project root. After implementing the main classes:

**Terminal 1 – server**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```

**Terminal 2 – client**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

The client should connect to `localhost:9090`. If you change the host or port, update both the code and this README.

## Required repository contents at submission

- Completed `src/main/proto/product.proto`
- Implemented repository, server and client source files
- `pom.xml`
- This README updated with your name(s), student number(s), exact run instructions and any incomplete features

Do not commit `target/`, generated code, passwords, tokens or private keys. Use meaningful commit messages. If your repository is private, grant the instructor access before submitting the URL.

## Useful Maven commands

```bash
mvn clean                 # Remove generated/compiled build output
mvn generate-sources      # Generate Protobuf and gRPC sources
mvn clean compile         # Generate sources and compile the application
mvn package               # Build the project JAR
```

## Notes

- All TODO sections of the starter project are implemented; the project compiles and runs.
- No database, Spring Boot or Docker is required for this laboratory.
- Do not edit generated Java source files manually.

## Official technical references

- [gRPC Java – official repository and Maven code-generation example](https://github.com/grpc/grpc-java)
- [gRPC Java – generated code guide](https://grpc.io/docs/languages/java/generated-code/)
- [Protocol Buffers – proto3 language guide](https://protobuf.dev/programming-guides/proto3/)
