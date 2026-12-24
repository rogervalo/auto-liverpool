@api
Feature: Liverpool product catalog API mocked with WireMock

  Scenario: GET returns the full catalog from the root JSON file
    When I send a GET request to "/api/v1/productos"
    Then the response status code should be 200
    And the response content type should be "application/json"
    And the response should be returned in less than 2000 ms
    And the catalog should contain at least 15 products
    And every product should expose id, sku, nombre and marca
    And every discounted price should be lower than or equal to its original price

  Scenario: GET returns a single product by its id
    When I send a GET request to "/api/v1/productos/1001"
    Then the response status code should be 200
    And the response should be returned in less than 2000 ms
    And the product id should be 1001
    And the product should belong to a non-empty category

  Scenario: GET returns 404 for an unknown product
    When I send a GET request to "/api/v1/productos/999999"
    Then the response status code should be 404
    And the response content type should be "application/json"
    And the error message should be "PRODUCTO_NO_ENCONTRADO"

  Scenario: POST creates an item in the cart
    When I send a POST request to "/api/v1/carrito" with body:
      """
      {"productoId":1001,"cantidad":2}
      """
    Then the response status code should be 201
    And the response content type should be "application/json"
    And the response should be returned in less than 2000 ms
    And the response should expose header "Location"
    And the cart item id should be 7001

  Scenario: PUT fully updates a product
    When I send a PUT request to "/api/v1/productos/1001" with body:
      """
      {"nombre":"iPhone 15 Pro","precioDescuento":17999.0}
      """
    Then the response status code should be 200
    And the updated product name should be "iPhone 15 Pro"
    And the updated discount price should be 17999.0

  Scenario: PATCH partially updates the product stock
    When I send a PATCH request to "/api/v1/productos/1001/stock" with body:
      """
      {"stock":42}
      """
    Then the response status code should be 200
    And the stock should be updated to 42
    And the product should remain available

  Scenario: DELETE removes an item from the cart
    When I send a DELETE request to "/api/v1/carrito/7001"
    Then the response status code should be 204
    And the response body should be empty
