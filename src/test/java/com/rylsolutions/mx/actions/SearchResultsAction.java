package com.rylsolutions.mx.actions;

import java.math.BigDecimal;
import java.util.List;

public interface SearchResultsAction {

    boolean isResultsPageDisplayed();

    String getResultsHeading();

    int getProductCount();

    int getPriceCount();

    void openFirstProduct();

    void openFirstProductWithJavascriptExecutor();

    List<String> collectProductTitles();

    List<BigDecimal> collectProductPrices();
}
