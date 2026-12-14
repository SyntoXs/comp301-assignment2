package com.example.product.repository;

import com.example.product.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Simple in-memory product repository (no database).
 */
public class ProductRepository {

    private final List<Product> products = new ArrayList<>();

    public ProductRepository() {
        products.add(createProduct(1, "Laptop", "15 inch laptop, 16 GB RAM", 1200.00, true, "Electronics", 4.5f));
        products.add(createProduct(2, "Smartphone", "128 GB smartphone", 800.00, true, "Electronics", 4.3f));
        products.add(createProduct(3, "Headphones", "Wireless headphones", 150.00, false, "Electronics", 4.0f));
        products.add(createProduct(4, "Clean Code", "Book by Robert C. Martin", 35.50, true, "Books", 4.8f));
        products.add(createProduct(5, "Design Patterns", "Gang of Four book", 42.00, false, "Books", 4.6f));
        products.add(createProduct(6, "Coffee Maker", "Filter coffee machine", 65.00, true, "Home", 4.1f));
        products.add(createProduct(7, "Desk Lamp", "LED desk lamp", 25.00, true, "Home", 3.9f));
        products.add(createProduct(8, "Backpack", "Laptop backpack, 20 L", 45.00, true, "Accessories", 4.2f));
        products.add(createProduct(9, "Wallet", "Leather wallet", 30.00, false, "Accessories", 3.7f));
    }

    private Product createProduct(int id, String name, String description, double price,
                                  boolean available, String category, float rating) {
        return Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
    }

    public Optional<Product> findById(int productId) {
        for (Product product : products) {
            if (product.getProductId() == productId) {
                return Optional.of(product);
            }
        }
        return Optional.empty();
    }

    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    public List<Product> findAvailable() {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.getAvailable()) {
                result.add(product);
            }
        }
        return result;
    }
}
