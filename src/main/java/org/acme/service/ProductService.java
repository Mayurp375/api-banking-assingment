package org.acme.service;

import io.agroal.api.AgroalDataSource;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.entity.Product;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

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

    @Inject
    AgroalDataSource dataSource;

    @Inject
    Logger logger;

    public Uni<Void> create(Product product) {
        return Uni.createFrom().item(() -> {
            try (var conn = dataSource.getConnection();
                 var stmt = conn.prepareStatement("INSERT INTO products (name,quantity, price, description) VALUES (?, ?, ?)")) {
                stmt.setString(1, product.getName());
                stmt.setInt(2, product.getQuantity());
                stmt.setDouble(3, product.getPrice());
                stmt.setString(4, product.getDescription());
                stmt.executeUpdate();
            } catch (SQLException e) {
                logger.log(Level.WARNING,"error occured while saving data {}",e.getMessage());
            }
            return null;
        });
    }

    public Uni<List<Product>> getAll() { /* SELECT * FROM products */
        return Uni.createFrom().item(() -> {
            List<Product> products = new ArrayList<>();
            try (var conn = dataSource.getConnection();
                 var stmt = conn.prepareStatement("SELECT * FROM products");
                 var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getInt("id"));
                    p.setName(rs.getString("name"));
                    p.setQuantity(rs.getInt("quantity"));
                    p.setPrice(rs.getDouble("price"));
                    p.setDescription(rs.getString("description"));
                    products.add(p);
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING,"error occurred while getting all data {}",e.getMessage());            }
            return products;
        });
    }
    public Uni<Product> getById(Long id) { /* SELECT WHERE id = ? */

        return Uni.createFrom().item(() -> {
            try (var conn = dataSource.getConnection();
                 var stmt = conn.prepareStatement("SELECT * FROM products WHERE id = ?")) {
                stmt.setLong(1, id);
                try (var rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Product p = new Product();
                        p.setId(rs.getInt("id"));
                        p.setName(rs.getString("name"));
                        p.setQuantity(rs.getInt("quantity"));
                        p.setPrice(rs.getDouble("price"));
                        p.setDescription(rs.getString("description"));
                        return p;
                    } else {
                        return null;
                    }
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING,"error occurred while getting data by id {}",e.getMessage());
                throw new RuntimeException(e);
            }
        });

    }
    public Uni<Void> update(Product product) { /* UPDATE WHERE id = ? */
        return Uni.createFrom().item(() -> {
            try (var conn = dataSource.getConnection();
                 var stmt = conn.prepareStatement("UPDATE products SET name = ?, quantity = ?, price = ?, description = ? ,id = ?WHERE id = ?")) {
                stmt.setString(1, product.getName());
                stmt.setDouble(2, product.getQuantity());
                stmt.setDouble(3, product.getPrice());
                stmt.setString(4, product.getDescription());
                stmt.setInt(5, product.getId());
                stmt.executeUpdate();
            } catch (SQLException e) {
                logger.log(Level.WARNING,"error occurred while update data {}",e.getMessage());
            }
            return null;
        });

    }
    public Uni<Void> delete(Long id) { /* DELETE WHERE id = ? */
        return Uni.createFrom().item(() -> {
            try (var conn = dataSource.getConnection();
                 var stmt = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
                stmt.setLong(1, id);
                stmt.executeUpdate();
            } catch (SQLException e) {
                logger.log(Level.WARNING,"error occurred while deleting data {}",e.getMessage());
            }
            return null;
        });

    }

}
