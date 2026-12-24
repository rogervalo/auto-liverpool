package com.rylsolutions.mx.actions;

public interface HomePageAction {

    void openHomepage();

    boolean isLogoDisplayed();

    boolean isSearchBoxDisplayed();

    void searchFor(String term);

    void searchUsingActions(String term);

    void hoverCategoriesMenu();

    boolean isCategoriesSubmenuDisplayed();

    boolean dismissOptionalPopups();
}
