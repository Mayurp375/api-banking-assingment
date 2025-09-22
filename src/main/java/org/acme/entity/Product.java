package org.acme.entity;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.JsonObject;

@ApplicationScoped
public class Product {
    private static int nextId = 1; // Starting ID

    private Integer id;

    private String  name;
    private String description;
    private Double price;
    private Integer quantity;

    public Product(JsonObject product) {
        this.id = nextId++;
        this.name = product.getString("name");
        this.description = product.getString("description");
        this.price = product.getJsonNumber("price").doubleValue();
        this.quantity = product.getInt("quantity");
    }

    public Product(String name, String description, Double price, Integer quantity) {
        this.id = nextId++;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    public Product() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

//    @Override
//    public String toString() {
//
//        io.vertx.core.json.JsonObject entries = new io.vertx.core.json.JsonObject(new Product(name,description,price,quantity).toString());
//        return entries.toString();
//    }
}
