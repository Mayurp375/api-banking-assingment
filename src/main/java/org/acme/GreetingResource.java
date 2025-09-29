package org.acme;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.Product;
import org.acme.service.ProductService;

import java.util.List;

@Path("/products")
public class GreetingResource {

    @Inject
    ProductService productService;

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response createProduct(Product product) {
        Product createdProduct = productService.createProduct(product);
        return Response.status(Response.Status.CREATED).entity(createdProduct).build();
    }

    @GET
    @Produces("application/json")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GET
    @Path("/{id}")
    @Produces("application/json")
    public Response getProductById(@PathParam("id") Integer id) {
        return productService.getProductById(id)
                .map(product -> Response.ok(product).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @PUT
    @Path("/{id}")
    @Consumes("application/json")
    public Response updateProduct(@PathParam("id") Integer id, Product updatedProduct) {
        return productService.updateProduct(id, updatedProduct)
                .map(product -> Response.ok(product).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") Integer id) {
        boolean removed = productService.deleteProduct(id);
        if (removed) {
            return Response.noContent().build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @GET
    @Path("/stock/{id}")
    public Response checkStockAvailability(@PathParam("id") Integer id, @QueryParam("count") Integer count) {
        boolean isAvailable = productService.checkStockAvailability(id, count);
        return isAvailable ?
                Response.ok("Stock is available").build() :
                Response.status(Response.Status.BAD_REQUEST).entity("Not enough stock").build();
    }

    @GET
    @Path("/sortedByPrice")
    @Produces("application/json")
    public List<Product> getProductsSortedByPrice() {
        return productService.getProductsSortedByPrice();
    }

    @POST
    @Path("/v1")
    public Uni<Response> create(Product product) {
        return productService.create(product).map(v -> Response.status(201).build());
    }

    @GET
    @Path("/v1")
    public Uni<List<Product>> getAll() {
        return productService.getAll();
    }

    @GET
    @Path("/v1/{id}")
    public Uni<Response> getById(@PathParam("id") Long id) {
        return productService.getById(id)
                .map(product -> product != null ? Response.ok(product).build() : Response.status(404).build());
    }

    @PUT
    @Path("/v1/{id}")
    public Uni<Response> update(@PathParam("id") Integer id, Product product) {
        product.setId(id);
        return productService.update(product).map(v -> Response.ok().build());
    }

    @DELETE
    @Path("/v1/{id}")
    public Uni<Response> delete(@PathParam("id") Long id) {
        return productService.delete(id).map(v -> Response.noContent().build());
    }
}
