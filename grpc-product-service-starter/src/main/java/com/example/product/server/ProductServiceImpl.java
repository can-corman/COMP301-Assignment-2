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
 * TODO: After defining product.proto and generating sources, extend the
 * generated ProductServiceGrpc.ProductServiceImplBase class.
 *
 * Implement the three RPC methods required by the lab handout:
 * - GetProduct: unary response; use NOT_FOUND for an unknown ID.
 * - GetAvailableProducts: return one response containing available products.
 * - StreamProducts: send available products individually to the observer.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;

    private static final boolean SIMULATE_DELAY = false;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }


    // TODO: Extend the generated service base class and override RPC methods.
    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        try {
            if (SIMULATE_DELAY) {
                Thread.sleep(3000); // Exceeds the client's 2-second deadline
            }

            Optional<Product> productOpt = repository.findById(request.getProductId());
            if (productOpt.isPresent()) {
                responseObserver.onNext(productOpt.get());
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Product not found with ID: " + request.getProductId())
                                .asRuntimeException()
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.INTERNAL.withDescription("Server interrupted").asRuntimeException());
        }
    }

    @Override
    public void getAvailableProducts(ProductListRequest request, StreamObserver<ProductListResponse> responseObserver) {
        List<Product> availableProducts = repository.findAvailable();
        ProductListResponse response = ProductListResponse.newBuilder()
                .addAllProducts(availableProducts)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            for (Product product : availableProducts) {
                responseObserver.onNext(product);
                Thread.sleep(300); // Small pause so streaming arrival is visible on the client
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Streaming interrupted")
                            .withCause(e)
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Error streaming products: " + e.getMessage())
                            .asRuntimeException()
            );
        }
    }
}
