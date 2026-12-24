package com.rylsolutions.mx.steps;

import com.rylsolutions.mx.actions.HomePageAction;
import com.rylsolutions.mx.actions.ProductAction;
import com.rylsolutions.mx.actions.SearchResultsAction;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SearchTestStep {

    @Autowired
    private HomePageAction homeAction;

    @Autowired
    private SearchResultsAction searchResultsAction;

    @Autowired
    private ProductAction productAction;

    @Given("the user is on the Liverpool homepage")
    public void theUserIsOnTheLiverpoolHomepage() {
        homeAction.openHomepage();
    }

    @Then("the Liverpool logo should be displayed")
    public void theLiverpoolLogoShouldBeDisplayed() {
        assertTrue(homeAction.isLogoDisplayed(), "The Liverpool logo is not displayed");
    }

    @Then("the search box should be displayed")
    public void theSearchBoxShouldBeDisplayed() {
        assertTrue(homeAction.isSearchBoxDisplayed(), "The search box is not displayed");
    }

    @When("the user searches for {string}")
    public void theUserSearchesFor(String term) {
        homeAction.searchFor(term);
    }

    @Then("the results heading should contain {string}")
    public void theResultsHeadingShouldContain(String expected) {
        assertTrue(searchResultsAction.isResultsPageDisplayed(), "The results page is not displayed");
        assertTrue(searchResultsAction.getResultsHeading().toLowerCase().contains(expected.toLowerCase()),
                "The results heading does not contain: " + expected);
    }

    @Then("at least one product card should be displayed")
    public void atLeastOneProductCardShouldBeDisplayed() {
        assertTrue(searchResultsAction.getProductCount() > 0, "No product cards were displayed");
    }

    @Then("at least one product price should be displayed")
    public void atLeastOneProductPriceShouldBeDisplayed() {
        assertTrue(searchResultsAction.getPriceCount() > 0, "No product prices were displayed");
    }

    @And("the user opens the first product")
    public void theUserOpensTheFirstProduct() {
        searchResultsAction.openFirstProduct();
    }

    @Then("the product page should display a product title")
    public void theProductPageShouldDisplayAProductTitle() {
        assertTrue(productAction.isProductPageDisplayed(), "The product page is not displayed");
        assertTrue(!productAction.getProductName().isEmpty(), "The product title is empty");
    }

    @And("the add to cart button should be displayed")
    public void theAddToCartButtonShouldBeDisplayed() {
        assertTrue(productAction.isAddToBagDisplayed(), "The add to cart button is not displayed");
    }
}
