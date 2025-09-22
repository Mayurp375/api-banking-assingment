package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.acme.entity.Product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private Integer currentId = 1; // Simple ID counter

    // Create a new product
    public Product createProduct(Product product) {
        product.setId(currentId++);
        products.add(product);
        return product;
    }

    // Get a list of all products
    public List<Product> getAllProducts() {
        return products;
    }

    // Get a product by ID
    public Optional<Product> getProductById(Integer id) {
        return products.stream().filter(product -> product.getId().equals(id)).findFirst();
    }

    // Update a product
    public Optional<Product> updateProduct(Integer id, Product updatedProduct) {
        return getProductById(id).map(product -> {
            product.setName(updatedProduct.getName());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setQuantity(updatedProduct.getQuantity());
            return product;
        });
    }

    // Delete a product
    public boolean deleteProduct(Integer id) {
        return products.removeIf(product -> product.getId().equals(id));
    }

    // Check stock availability
    public boolean checkStockAvailability(Integer id, Integer count) {
        return getProductById(id).map(product -> product.getQuantity() >= count).orElse(false);
    }

    // Get products sorted by price
    public List<Product> getProductsSortedByPrice() {
        return products.stream()
                .sorted(Comparator.comparing(Product::getPrice))
                .toList();
    }
}
