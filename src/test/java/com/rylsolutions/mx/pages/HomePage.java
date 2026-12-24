package com.rylsolutions.mx.pages;

import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class HomePage {

    public static final String URL = "https://www.liverpool.com.mx/tienda/home";

    @FindBy(css = "input[aria-label='Buscar por producto, categoría y más...']")
    private WebElement searchInput;

    @FindBy(css = "[data-testid$='-header-logo-image']")
    private WebElement logo;

    @FindBy(css = "[data-testid$='-header-search-search-custom-icon']")
    private WebElement searchButton;

    @FindBy(css = "[data-testid$='-header-button-category']")
    private WebElement categoriesButton;

    @FindBy(css = "[data-testid$='-header-menu-mobile-container']")
    private WebElement categoriesPanel;

    public HomePage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public WebElement getSearchInput() {
        return searchInput;
    }

    public WebElement getLogo() {
        return logo;
    }

    public WebElement getSearchButton() {
        return searchButton;
    }

    public WebElement getCategoriesButton() {
        return categoriesButton;
    }

    public WebElement getCategoriesPanel() {
        return categoriesPanel;
    }
}
