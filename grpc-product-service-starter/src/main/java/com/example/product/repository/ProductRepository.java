package com.example.product.repository;

import com.example.product.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * TODO: Implement an in-memory repository containing at least seven products.
 * Include several categories and both available and unavailable products.
 *
 * After completing product.proto, import the generated Product message and
 * implement the methods below.
 */
public class ProductRepository {

    // TODO: Store products in an appropriate collection.
    private final Map<Integer, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        addProduct(Product.newBuilder()
                .setProductId(1)
                .setName("Wireless Headphones")
                .setDescription("Headphones")
                .setPrice(149.99)
                .setAvailable(true)
                .setCategory("Electronics")
                .setRating(4.7f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(2)
                .setName("Mechanical Keyboard")
                .setDescription("Keyboard")
                .setPrice(89.50)
                .setAvailable(false)
                .setCategory("Electronics")
                .setRating(4.5f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(3)
                .setName("Book1")
                .setDescription("Book")
                .setPrice(45.00)
                .setAvailable(true)
                .setCategory("Books")
                .setRating(4.9f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(4)
                .setName("Book2")
                .setDescription("Book")
                .setPrice(34.99)
                .setAvailable(true)
                .setCategory("Books")
                .setRating(4.6f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(5)
                .setName("Coffee Mug")
                .setDescription("Mug")
                .setPrice(18.00)
                .setAvailable(true)
                .setCategory("Home")
                .setRating(4.3f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(6)
                .setName("Desk Lamp")
                .setDescription("Lamp")
                .setPrice(42.00)
                .setAvailable(false)
                .setCategory("Home")
                .setRating(4.2f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(7)
                .setName("Leather Laptop Sleeve")
                .setDescription("Sleeve")
                .setPrice(29.99)
                .setAvailable(true)
                .setCategory("Accessories")
                .setRating(4.4f)
                .build());
    }

    private void addProduct(Product product) {
        products.put(product.getProductId(), product);
    }

    public Optional<com.example.product.Product> findById(int productId) {
        // TODO: Find and return a product by its ID.
        return Optional.ofNullable(products.get(productId));
    }

    public List<com.example.product.Product> findAll() {
        // TODO: Return all products.
        return new ArrayList<>(products.values());
    }

    public List<com.example.product.Product> findAvailable() {
        // TODO: Return only products whose available field is true.
        return products.values().stream()
                .filter(Product::getAvailable)
                .collect(Collectors.toList());
    }
}
