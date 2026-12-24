package com.rylsolutions.mx.actions.impl;

import com.rylsolutions.mx.actions.SearchResultsAction;
import com.rylsolutions.mx.pages.SearchResultsPage;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
@ScenarioScope
public class SearchResultsActionsImpl implements SearchResultsAction {

    private static final Logger log = LoggerFactory.getLogger(SearchResultsActionsImpl.class);

    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    @Autowired
    private SearchResultsPage searchResultsPage;

    @Autowired
    private WebDriver driver;

    @Override
    public boolean isResultsPageDisplayed() {
        driverWait().until(ExpectedConditions.visibilityOf(searchResultsPage.getResultsHeading()));
        return searchResultsPage.getResultsHeading().isDisplayed();
    }

    @Override
    public String getResultsHeading() {
        driverWait().until(ExpectedConditions.visibilityOf(searchResultsPage.getResultsHeading()));
        return searchResultsPage.getResultsHeading().getText().trim();
    }

    @Override
    public int getProductCount() {
        driverWait().until(d -> searchResultsPage.getProductLinks().stream()
                .anyMatch(SearchResultsActionsImpl::isDisplayedSafely));
        return searchResultsPage.getProductLinks().size();
    }

    @Override
    public int getPriceCount() {
        driverWait().until(ExpectedConditions.visibilityOf(searchResultsPage.getResultsHeading()));
        return searchResultsPage.getProductPrices().size();
    }

    @Override
    public void openFirstProduct() {
        driverWait().until(d -> !searchResultsPage.getProductLinks().isEmpty()
                && isDisplayedSafely(searchResultsPage.getProductLinks().get(0)));
        searchResultsPage.getProductLinks().get(0).click();
    }

    @Override
    public void openFirstProductWithJavascriptExecutor() {
        driverWait().until(d -> !searchResultsPage.getProductLinks().isEmpty());
        WebElement firstProduct = searchResultsPage.getProductLinks().get(0);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", firstProduct);
        driverWait().until(ExpectedConditions.elementToBeClickable(firstProduct));
        js.executeScript("arguments[0].click();", firstProduct);
    }

    @Override
    public List<String> collectProductTitles() {
        driverWait().until(d -> !searchResultsPage.getProductLinks().isEmpty());
        List<String> titles = new ArrayList<>();
        List<WebElement> titleElements = driver.findElements(searchResultsPage.getProductTitleLocator());
        if (!titleElements.isEmpty()) {
            for (WebElement titleElement : titleElements) {
                String text = textSafely(titleElement);
                if (text != null && !text.isBlank()) {
                    titles.add(text);
                }
            }
        }
        if (titles.isEmpty()) {
            for (WebElement productLink : searchResultsPage.getProductLinks()) {
                String text = textSafely(productLink);
                if (text != null && !text.isBlank()) {
                    titles.add(text);
                }
            }
        }
        return titles;
    }

    @Override
    public List<BigDecimal> collectProductPrices() {
        driverWait().until(d -> !searchResultsPage.getProductPrices().isEmpty());
        List<BigDecimal> prices = new ArrayList<>();
        for (WebElement priceElement : searchResultsPage.getProductPrices()) {
            try {
                if (!priceElement.isDisplayed()) {
                    continue;
                }
                String raw = priceElement.getText().replaceAll("[^0-9.,]", "").replace(",", "");
                if (!raw.isBlank()) {
                    prices.add(new BigDecimal(raw));
                }
            } catch (StaleElementReferenceException e) {
                log.debug("Precio omitido por elemento obsoleto: {}", e.getMessage());
            } catch (Exception e) {
                log.debug("Precio no interpretable: {}", e.getMessage());
            }
        }
        return prices;
    }

    private String textSafely(WebElement element) {
        try {
            if (element.isDisplayed()) {
                return element.getText().trim();
            }
        } catch (StaleElementReferenceException e) {
            log.debug("Elemento obsoleto al leer texto: {}", e.getMessage());
        } catch (Exception e) {
            log.debug("No fue posible leer el texto del elemento: {}", e.getMessage());
        }
        return null;
    }

    private static boolean isDisplayedSafely(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private WebDriverWait driverWait() {
        return new WebDriverWait(driver, TIMEOUT);
    }
}
