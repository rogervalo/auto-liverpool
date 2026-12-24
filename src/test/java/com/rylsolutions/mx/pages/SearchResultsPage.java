package com.rylsolutions.mx.pages;

import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ScenarioScope
public class SearchResultsPage {

    @FindBy(css = "h1[data-testid='plp-page-heading-title-title']")
    private WebElement resultsHeading;

    @FindBy(css = "#plp-page-card-product-list [data-testid$='-card-card-link']")
    private List<WebElement> productLinks;

    @FindBy(css = "[data-testid$='-price']")
    private List<WebElement> productPrices;

    private static final By PRODUCT_TITLE_LOCATOR =
            By.cssSelector("#plp-page-card-product-list [data-testid$='-card-title'], #plp-page-card-product-list [data-testid$='-card-name']");

    public SearchResultsPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public WebElement getResultsHeading() {
        return resultsHeading;
    }

    public List<WebElement> getProductLinks() {
        return productLinks;
    }

    public List<WebElement> getProductPrices() {
        return productPrices;
    }

    public By getProductTitleLocator() {
        return PRODUCT_TITLE_LOCATOR;
    }
}
