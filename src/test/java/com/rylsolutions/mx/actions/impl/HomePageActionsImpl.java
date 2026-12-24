package com.rylsolutions.mx.actions.impl;

import com.rylsolutions.mx.actions.HomePageAction;
import com.rylsolutions.mx.pages.HomePage;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
@ScenarioScope
public class HomePageActionsImpl implements HomePageAction {

    private static final Logger log = LoggerFactory.getLogger(HomePageActionsImpl.class);

    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    @Autowired
    private HomePage homePage;

    @Autowired
    private WebDriver driver;

    @Override
    public void openHomepage() {
        driver.get(HomePage.URL);
        driverWait().until(ExpectedConditions.visibilityOf(homePage.getSearchInput()));
    }

    @Override
    public boolean isLogoDisplayed() {
        driverWait().until(ExpectedConditions.visibilityOf(homePage.getLogo()));
        return homePage.getLogo().isDisplayed();
    }

    @Override
    public boolean isSearchBoxDisplayed() {
        driverWait().until(ExpectedConditions.visibilityOf(homePage.getSearchInput()));
        return homePage.getSearchInput().isDisplayed();
    }

    @Override
    public void searchFor(String term) {
        WebElement searchInput = homePage.getSearchInput();
        driverWait().until(ExpectedConditions.visibilityOf(searchInput));
        searchInput.clear();
        searchInput.sendKeys(term);
        searchInput.sendKeys(Keys.ENTER);
    }

    @Override
    public void searchUsingActions(String term) {
        WebElement searchInput = homePage.getSearchInput();
        driverWait().until(ExpectedConditions.elementToBeClickable(searchInput));
        new Actions(driver)
                .moveToElement(searchInput)
                .click()
                .sendKeys(term)
                .sendKeys(Keys.ENTER)
                .perform();
    }

    @Override
    public void hoverCategoriesMenu() {
        WebElement categoriesButton = homePage.getCategoriesButton();
        driverWait().until(ExpectedConditions.elementToBeClickable(categoriesButton));
        new Actions(driver)
                .moveToElement(categoriesButton)
                .pause(Duration.ofMillis(700))
                .perform();
    }

    @Override
    public boolean isCategoriesSubmenuDisplayed() {
        try {
            driverWait(Duration.ofSeconds(8)).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOf(homePage.getCategoriesPanel()),
                    ExpectedConditions.attributeContains(homePage.getCategoriesButton(), "aria-expanded", "true")));
            WebElement panel = homePage.getCategoriesPanel();
            if (panel != null && panel.isDisplayed()) {
                return true;
            }
            String expanded = homePage.getCategoriesButton().getAttribute("aria-expanded");
            return "true".equalsIgnoreCase(expanded);
        } catch (Exception e) {
            log.debug("El submenú de categorías no se desplegó: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean dismissOptionalPopups() {
        boolean dismissed = false;
        List<String> candidateSelectors = List.of(
                "#onetrust-banner-sdk .ot-close-btn",
                "#onetrust-consent-sdk button",
                "[data-testid$='-location-modal'] [aria-label='Cerrar']",
                "[data-testid$='-promo-modal'] [aria-label='Cerrar']",
                "[data-testid$='-cookie-banner'] button",
                "[role='dialog'] [aria-label*='errar']",
                "[role='dialog'] button[aria-label*='Cerrar']");
        for (String selector : candidateSelectors) {
            try {
                for (WebElement element : driver.findElements(org.openqa.selenium.By.cssSelector(selector))) {
                    if (element.isDisplayed() && element.isEnabled()) {
                        element.click();
                        dismissed = true;
                        log.info("Popup opcional cerrado con el selector: {}", selector);
                    }
                }
            } catch (Exception e) {
                log.debug("Selector de popup opcional omitido '{}': {}", selector, e.getMessage());
            }
        }
        return dismissed;
    }

    private WebDriverWait driverWait() {
        return driverWait(TIMEOUT);
    }

    private WebDriverWait driverWait(Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }
}
