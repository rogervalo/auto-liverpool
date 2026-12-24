package com.rylsolutions.mx.actions.impl;

import com.rylsolutions.mx.actions.ProductAction;
import com.rylsolutions.mx.pages.ProductPage;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ScenarioScope
public class ProductActionsImpl implements ProductAction {

    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    @Autowired
    private ProductPage productPage;

    @Autowired
    private WebDriver driver;

    @Override
    public boolean isProductPageDisplayed() {
        driverWait().until(ExpectedConditions.visibilityOf(productPage.getProductName()));
        return productPage.getProductName().isDisplayed();
    }

    @Override
    public String getProductName() {
        driverWait().until(ExpectedConditions.visibilityOf(productPage.getProductName()));
        return productPage.getProductName().getText().trim();
    }

    @Override
    public boolean isAddToBagDisplayed() {
        driverWait().until(ExpectedConditions.visibilityOf(productPage.getAddToBagButton()));
        return productPage.getAddToBagButton().isDisplayed();
    }

    @Override
    public boolean isDocumentReady() {
        Object readyState = ((JavascriptExecutor) driver).executeScript("return document.readyState;");
        return "complete".equals(String.valueOf(readyState));
    }

    private WebDriverWait driverWait() {
        return new WebDriverWait(driver, TIMEOUT);
    }
}
