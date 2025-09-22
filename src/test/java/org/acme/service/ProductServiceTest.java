package org.acme.service;

import org.acme.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
    }

    @Test
    void testCreateProduct() {
        Product product = new Product();
        product.setName("Laptop");
        product.setDescription("Gaming laptop");
        product.setPrice(1500.0);
        product.setQuantity(10);

        Product created = productService.createProduct(product);

        assertNotNull(created.getId());
        assertEquals("Laptop", created.getName());
        assertEquals(1, productService.getAllProducts().size());
    }

    @Test
    void testGetProductById() {
        Product product = new Product();
        product.setName("Phone");
        product.setDescription("Smartphone");
        product.setPrice(999.99);
        product.setQuantity(5);

        Product created = productService.createProduct(product);

        Optional<Product> found = productService.getProductById(created.getId());

        assertTrue(found.isPresent());
        assertEquals("Phone", found.get().getName());
    }

    @Test
    void testUpdateProduct() {
        Product product = new Product();
        product.setName("Tablet");
        product.setDescription("Android tablet");
        product.setPrice(500.0);
        product.setQuantity(20);

        Product created = productService.createProduct(product);

        Product updated = new Product();
        updated.setName("Updated Tablet");
        updated.setDescription("Updated description");
        updated.setPrice(600.0);
        updated.setQuantity(25);

        Optional<Product> updatedProduct = productService.updateProduct(created.getId(), updated);

        assertTrue(updatedProduct.isPresent());
        assertEquals("Updated Tablet", updatedProduct.get().getName());
        assertEquals(600.0, updatedProduct.get().getPrice());
    }

    @Test
    void testDeleteProduct() {
        Product product = new Product();
        product.setName("Mouse");
        product.setDescription("Wireless mouse");
        product.setPrice(30.0);
        product.setQuantity(50);

        Product created = productService.createProduct(product);
        boolean deleted = productService.deleteProduct(created.getId());

        assertTrue(deleted);
        assertTrue(productService.getProductById(created.getId()).isEmpty());
    }

    @Test
    void testCheckStockAvailability() {
        Product product = new Product();
        product.setName("Keyboard");
        product.setDescription("Mechanical keyboard");
        product.setPrice(120.0);
        product.setQuantity(15);

        Product created = productService.createProduct(product);

        assertTrue(productService.checkStockAvailability(created.getId(), 10));
        assertFalse(productService.checkStockAvailability(created.getId(), 20));
    }

    @Test
    void testGetProductsSortedByPrice() {
        Product p1 = new Product();
        p1.setName("A");
        p1.setDescription("Cheap");
        p1.setPrice(100.0);
        p1.setQuantity(10);

        Product p2 = new Product();
        p2.setName("B");
        p2.setDescription("Expensive");
        p2.setPrice(500.0);
        p2.setQuantity(5);

        Product p3 = new Product();
        p3.setName("C");
        p3.setDescription("Mid");
        p3.setPrice(300.0);
        p3.setQuantity(20);

        productService.createProduct(p1);
        productService.createProduct(p2);
        productService.createProduct(p3);

        List<Product> sorted = productService.getProductsSortedByPrice();

        assertEquals(100.0, sorted.get(0).getPrice());
        assertEquals(300.0, sorted.get(1).getPrice());
        assertEquals(500.0, sorted.get(2).getPrice());
    }
}