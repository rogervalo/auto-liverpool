@alumnium
Feature: Experiencias de compra en Liverpool asistidas por Alumnium

  Scenario: Búsqueda de un producto en Liverpool
    Given el usuario abre la tienda en línea de Liverpool
    When el usuario busca el producto "iphone"
    Then el usuario debería ver resultados de búsqueda para "iphone"

  Scenario: Aplicación de un filtro de marca
    Given el usuario abre la tienda en línea de Liverpool
    When el usuario busca el producto "iphone"
    And el usuario aplica el filtro de marca "Apple"
    Then el usuario debería ver productos de la marca "Apple"

  Scenario: Visualización del detalle de un producto
    Given el usuario abre la tienda en línea de Liverpool
    When el usuario busca el producto "iphone"
    And el usuario abre el primer producto de los resultados
    Then el usuario debería ver el detalle del producto con su botón de compra

  Scenario: Agregar un artículo a la bolsa
    Given el usuario abre la tienda en línea de Liverpool
    When el usuario busca el producto "iphone"
    And el usuario agrega el primer producto a la bolsa
    Then el usuario debería ver una confirmación de que el producto se agregó a la bolsa

  Scenario: Validar el contador de la bolsa
    Given el usuario abre la tienda en línea de Liverpool
    When el usuario busca el producto "iphone"
    And el usuario agrega el primer producto a la bolsa
    Then el contador de la bolsa debería mostrar al menos un artículo
