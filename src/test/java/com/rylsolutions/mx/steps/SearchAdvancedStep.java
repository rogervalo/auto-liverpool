package com.rylsolutions.mx.steps;

import com.rylsolutions.mx.actions.HomePageAction;
import com.rylsolutions.mx.actions.ProductAction;
import com.rylsolutions.mx.actions.SearchResultsAction;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SearchAdvancedStep {

    @Autowired
    private HomePageAction homeAction;

    @Autowired
    private SearchResultsAction searchResultsAction;

    @Autowired
    private ProductAction productAction;

    @Then("at least one collected product card should mention {string}")
    public void atLeastOneCollectedProductCardShouldMention(String term) {
        List<String> titles = searchResultsAction.collectProductTitles();
        assertFalse(titles.isEmpty(), "No product titles were collected with findElements");
        assertTrue(titles.stream().anyMatch(title -> title.toLowerCase().contains(term.toLowerCase())),
                "None of the collected titles contains '" + term + "': " + titles);
    }

    @Then("at least one collected product price should be lower than {int}")
    public void atLeastOneCollectedProductPriceShouldBeLowerThan(int maximum) {
        List<BigDecimal> prices = searchResultsAction.collectProductPrices();
        assertFalse(prices.isEmpty(), "No product prices were collected with findElements");
        BigDecimal limit = BigDecimal.valueOf(maximum);
        assertTrue(prices.stream().anyMatch(price -> price.compareTo(limit) < 0),
                "None of the collected prices is lower than " + maximum + ": " + prices);
    }

    @When("the user hovers over the categories menu")
    public void theUserHoversOverTheCategoriesMenu() {
        homeAction.hoverCategoriesMenu();
    }

    @Then("the categories submenu should be displayed")
    public void theCategoriesSubmenuShouldBeDisplayed() {
        assertTrue(homeAction.isCategoriesSubmenuDisplayed(), "The categories submenu was not displayed after hover");
    }

    @When("the user types {string} into the search box and presses ENTER")
    public void theUserTypesIntoTheSearchBoxAndPressesEnter(String term) {
        homeAction.searchUsingActions(term);
    }

    @When("the user opens the first product using JavascriptExecutor")
    public void theUserOpensTheFirstProductUsingJavascriptExecutor() {
        searchResultsAction.openFirstProductWithJavascriptExecutor();
    }

    @And("the DOM should report a ready document state")
    public void theDomShouldReportAReadyDocumentState() {
        assertTrue(productAction.isDocumentReady(), "The document.readyState is not 'complete'");
    }

    @When("the user dismisses any optional popup")
    public void theUserDismissesAnyOptionalPopup() {
        homeAction.dismissOptionalPopups();
    }
}
