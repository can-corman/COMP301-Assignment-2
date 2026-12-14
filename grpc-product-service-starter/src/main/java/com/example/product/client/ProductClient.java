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
 * TODO: Connect to localhost:9090 using a ManagedChannel and generated stub(s).
 * Implement the unary calls, NOT_FOUND handling, a two-second deadline,
 * server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ManagedChannel.
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(HOST, PORT)
                .usePlaintext()
                .build();
        try {
        // TODO: Create generated blocking/asynchronous stub(s).
            ProductServiceGrpc.ProductServiceBlockingStub blockingStub =
                    ProductServiceGrpc.newBlockingStub(channel);
        // TODO: Test GetProduct and GetAvailableProducts.,
            System.out.println("=== Unary RPC: GetProduct ===");
            int[] existingIds = {1, 3, 7};
            for (int id : existingIds) {
                Product product = blockingStub.getProduct(
                        ProductRequest.newBuilder().setProductId(id).build()
                );
                displayProduct(product);
            }

            System.out.println("\n=== Unary RPC: GetAvailableProducts ===");
            ProductListResponse availableResponse = blockingStub.getAvailableProducts(
                    ProductListRequest.newBuilder().build()
            );
            for (Product product : availableResponse.getProductsList()) {
                displayProduct(product);
            }
        // TODO: Test NOT_FOUND and withDeadlineAfter(2, TimeUnit.SECONDS).
            System.out.println("\n=== Error Handling: NOT_FOUND ===");
            try {
                blockingStub.getProduct(
                        ProductRequest.newBuilder().setProductId(999).build()
                );
            } catch (StatusRuntimeException e) {
                System.out.println("Caught status code: " + e.getStatus().getCode());
                System.out.println("Description: " + e.getStatus().getDescription());
                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("Verified: gRPC status is NOT_FOUND.");
                }
            }

            System.out.println("\n=== Deadline Handling: 2 Seconds ===");
            try {
                Product product = blockingStub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(1).build());
                System.out.println("Succeeded within 2s deadline: " + product.getName());
            } catch (StatusRuntimeException e) {
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("Verified: Call exceeded deadline (DEADLINE_EXCEEDED).");
                } else {
                    System.out.println("Unexpected RPC error: " + e.getStatus());
                }
            }
        // TODO: Consume StreamProducts and display products as they arrive.
            System.out.println("\n=== Server Streaming: StreamProducts ===");
            Iterator<Product> productStream = blockingStub.streamProducts(
                    ProductListRequest.newBuilder().build()
            );
            while (productStream.hasNext()) {
                Product streamedProduct = productStream.next();
                System.out.print("[Streamed] ");
                displayProduct(streamedProduct);
            }

            // 6. Verify Protobuf serialization & deserialization (Task 5.1)
            System.out.println("\n=== Serialization & Deserialization (ID = 150) ===");
            ProductRequest request = ProductRequest.newBuilder()
                    .setProductId(150)
                    .build();
            byte[] data = request.toByteArray();

            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < data.length; i++) {
                hex.append(String.format("%02X", data[i] & 0xFF));
                if (i < data.length - 1) {
                    hex.append(" ");
                }
            }
            System.out.println("Serialized hex: " + hex);

            ProductRequest decoded = ProductRequest.parseFrom(data);
            System.out.println("Decoded productId: " + decoded.getProductId());

        } finally {
        // TODO: Shut down the channel in a finally block.
            channel.shutdown();
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        }

    }
    private static void displayProduct(Product product) {
        System.out.printf("ID: %d | %s (%s) | $%.2f | Available: %b | Rating: %.1f%n",
                product.getProductId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getAvailable(),
                product.getRating());
    }
}
