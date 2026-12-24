package com.rylsolutions.mx.pages;

import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class ProductPage {

    @FindBy(tagName = "h1")
    private WebElement productName;

    @FindBy(css = "[data-testid='add-to-bag-button']")
    private WebElement addToBagButton;

    public ProductPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public WebElement getProductName() {
        return productName;
    }

    public WebElement getAddToBagButton() {
        return addToBagButton;
    }
}
