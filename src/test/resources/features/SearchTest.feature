@ui
Feature: Product search on Liverpool

  Background:
    Given the user is on the Liverpool homepage

  Scenario: Homepage displays the logo and the search box
    Then the Liverpool logo should be displayed
    And the search box should be displayed

  Scenario: Searching for a product shows the results page
    When the user searches for "iphone"
    Then the results heading should contain "iphone"

  Scenario: Search results display product cards with price
    When the user searches for "iphone"
    Then at least one product card should be displayed
    And at least one product price should be displayed

  Scenario: Opening the first result shows the product detail page
    When the user searches for "iphone"
    And the user opens the first product
    Then the product page should display a product title
    And the add to cart button should be displayed

  Scenario: Product cards are iterated and filtered with findElements
    When the user searches for "iphone"
    Then at least one collected product card should mention "iphone"
    And at least one collected product price should be lower than 100000

  Scenario: Hovering over the categories menu displays its submenu
    When the user hovers over the categories menu
    Then the categories submenu should be displayed

  Scenario: The search box is submitted with ENTER through the Actions class
    When the user types "iphone" into the search box and presses ENTER
    Then the results heading should contain "iphone"

  Scenario: The first product is opened with JavascriptExecutor
    When the user searches for "iphone"
    And the user opens the first product using JavascriptExecutor
    Then the product page should display a product title
    And the DOM should report a ready document state

  Scenario: Optional popups are dismissed without breaking the flow
    When the user dismisses any optional popup
    Then the search box should be displayed
