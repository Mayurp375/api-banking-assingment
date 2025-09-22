package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.acme.entity.Product;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class GreetingResourceTest {
    @Test
    void testHelloEndpoint() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello from Quarkus REST"));
    }

    @Test
    public void testCreateProduct() {
        Product product = new Product();
        product.setName("Test Laptop");
        product.setDescription("A test laptop");
        product.setPrice(1200.0);
        product.setQuantity(5);

        given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/hello")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Test Laptop"));
    }

    @Test
    public void testGetAllProducts() {
        when()
                .get("/hello")
                .then()
                .statusCode(200)
                .body("$", not(empty()));
    }

    @Test
    public void testGetProductById() {
        // First create a product
        Product product = new Product();
        product.setName("Phone");
        product.setDescription("Smartphone");
        product.setPrice(800.0);
        product.setQuantity(10);

        int id = given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/hello")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Now fetch by ID
        given()
                .pathParam("id", id)
                .when()
                .get("/hello/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("Phone"));
    }

    @Test
    public void testUpdateProduct() {
        Product product = new Product();
        product.setName("Old Name");
        product.setDescription("Old Desc");
        product.setPrice(500.0);
        product.setQuantity(10);

        int id = given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/hello")
                .then()
                .statusCode(201)
                .extract().path("id");

        Product updated = new Product();
        updated.setName("New Name");
        updated.setDescription("Updated Desc");
        updated.setPrice(999.0);
        updated.setQuantity(99);

        given()
                .pathParam("id", id)
                .contentType(ContentType.JSON)
                .body(updated)
                .when()
                .put("/hello/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo("New Name"));
    }

    @Test
    public void testDeleteProduct() {
        Product product = new Product();
        product.setName("ToDelete");
        product.setDescription("To be deleted");
        product.setPrice(100.0);
        product.setQuantity(1);

        int id = given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/hello")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Now delete it
        given()
                .pathParam("id", id)
                .when()
                .delete("/hello/{id}")
                .then()
                .statusCode(204);

        // Now check it's gone
        given()
                .pathParam("id", id)
                .when()
                .get("/hello/{id}")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCheckStockAvailability() {
        Product product = new Product();
        product.setName("StockTest");
        product.setDescription("Stock test");
        product.setPrice(100.0);
        product.setQuantity(10);

        int id = given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/hello")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Stock available
        given()
                .pathParam("id", id)
                .queryParam("count", 5)
                .when()
                .get("/hello/stock/{id}")
                .then()
                .statusCode(200)
                .body(containsString("Stock is available"));

        // Stock not available
        given()
                .pathParam("id", id)
                .queryParam("count", 20)
                .when()
                .get("/hello/stock/{id}")
                .then()
                .statusCode(400)
                .body(containsString("Not enough stock"));
    }

    @Test
    public void testGetProductsSortedByPrice() {
        Product p1 = new Product();
        p1.setName("Cheap");
        p1.setDescription("Cheap product");
        p1.setPrice(10.0);
        p1.setQuantity(2);

        Product p2 = new Product();
        p2.setName("Expensive");
        p2.setDescription("Expensive product");
        p2.setPrice(1000.0);
        p2.setQuantity(2);

        given().contentType(ContentType.JSON).body(p1).post("/hello").then().statusCode(201);
        given().contentType(ContentType.JSON).body(p2).post("/hello").then().statusCode(201);

        when()
                .get("/hello/sortedByPrice")
                .then()
                .statusCode(200)
                .body("[0].price", lessThanOrEqualTo(100.0f))
                .body("[1].price", greaterThanOrEqualTo(100.0f));
    }

}