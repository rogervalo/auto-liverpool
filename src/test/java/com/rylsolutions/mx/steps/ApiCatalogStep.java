package com.rylsolutions.mx.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ApiCatalogStep {

    private Response response;

    @When("I send a GET request to {string}")
    public void iSendAGetRequestTo(String path) {
        response = given()
                .accept(ContentType.JSON)
                .when()
                .get(path);
    }

    @When("I send a POST request to {string} with body:")
    public void iSendAPostRequestToWithBody(String path, String body) {
        response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post(path);
    }

    @When("I send a PUT request to {string} with body:")
    public void iSendAPutRequestToWithBody(String path, String body) {
        response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put(path);
    }

    @When("I send a PATCH request to {string} with body:")
    public void iSendAPatchRequestToWithBody(String path, String body) {
        response = given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .patch(path);
    }

    @When("I send a DELETE request to {string}")
    public void iSendADeleteRequestTo(String path) {
        response = given()
                .when()
                .delete(path);
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expected) {
        assertEquals(expected, response.statusCode(), "Unexpected status code");
    }

    @Then("the response content type should be {string}")
    public void theResponseContentTypeShouldBe(String expected) {
        assertThat(response.header("Content-Type"), notNullValue());
        assertThat(response.header("Content-Type"), containsString(expected));
    }

    @Then("the response should be returned in less than {int} ms")
    public void theResponseShouldBeReturnedInLessThan(int maxMillis) {
        assertThat(response.time(), lessThan((long) maxMillis));
    }

    @Then("the catalog should contain at least {int} products")
    public void theCatalogShouldContainAtLeast(int minimum) {
        List<Map<String, Object>> products = response.jsonPath().getList("catalogo.productos");
        assertThat(products.size(), greaterThanOrEqualTo(minimum));
        assertThat(response.jsonPath().getInt("catalogo.total"), greaterThanOrEqualTo(minimum));
    }

    @Then("every product should expose id, sku, nombre and marca")
    public void everyProductShouldExposeIdSkuNombreAndMarca() {
        List<Map<String, Object>> products = response.jsonPath().getList("catalogo.productos");
        for (Map<String, Object> product : products) {
            assertNotNull(product.get("id"), "Producto sin id: " + product);
            assertNotNull(product.get("sku"), "Producto sin sku: " + product);
            assertNotNull(product.get("nombre"), "Producto sin nombre: " + product);
            assertNotNull(product.get("marca"), "Producto sin marca: " + product);
        }
    }

    @Then("every discounted price should be lower than or equal to its original price")
    public void everyDiscountedPriceShouldBeLowerThanOrEqualToItsOriginalPrice() {
        List<Map<String, Object>> products = response.jsonPath().getList("catalogo.productos");
        for (Map<String, Object> product : products) {
            double original = ((Number) product.get("precioOriginal")).doubleValue();
            double discounted = ((Number) product.get("precioDescuento")).doubleValue();
            assertTrue(discounted <= original,
                    "precioDescuento mayor a precioOriginal en: " + product.get("nombre"));
        }
    }

    @Then("the product id should be {int}")
    public void theProductIdShouldBe(int expected) {
        assertEquals(expected, response.jsonPath().getInt("id"), "Unexpected product id");
    }

    @Then("the product should belong to a non-empty category")
    public void theProductShouldBelongToANonEmptyCategory() {
        String category = response.jsonPath().getString("categoria");
        assertNotNull(category, "The product has no category");
        assertThat(category, notNullValue());
        assertTrue(!category.isBlank(), "The product category is empty");
    }

    @Then("the error message should be {string}")
    public void theErrorMessageShouldBe(String expected) {
        assertEquals(expected, response.jsonPath().getString("error"), "Unexpected error message");
    }

    @Then("the response should expose header {string}")
    public void theResponseShouldExposeHeader(String headerName) {
        assertThat(response.header(headerName), notNullValue());
    }

    @Then("the cart item id should be {int}")
    public void theCartItemIdShouldBe(int expected) {
        assertEquals(expected, response.jsonPath().getInt("id"), "Unexpected cart item id");
    }

    @Then("the updated product name should be {string}")
    public void theUpdatedProductNameShouldBe(String expected) {
        assertEquals(expected, response.jsonPath().getString("nombre"), "Unexpected product name");
    }

    @Then("the updated discount price should be {double}")
    public void theUpdatedDiscountPriceShouldBe(double expected) {
        assertThat(response.jsonPath().getDouble("precioDescuento"), equalTo(expected));
    }

    @Then("the stock should be updated to {int}")
    public void theStockShouldBeUpdatedTo(int expected) {
        assertEquals(expected, response.jsonPath().getInt("stock"), "Unexpected stock value");
    }

    @Then("the product should remain available")
    public void theProductShouldRemainAvailable() {
        assertTrue(response.jsonPath().getBoolean("disponible"), "The product should remain available");
    }

    @Then("the response body should be empty")
    public void theResponseBodyShouldBeEmpty() {
        String body = response.asString();
        assertTrue(body == null || body.isBlank(), "Expected an empty body but got: " + body);
    }
}
