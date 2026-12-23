package com.practicesoftwaretesting.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import com.practicesoftwaretesting.pages.components.FilterComponent;
import com.practicesoftwaretesting.pages.components.HeaderComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Home page containing products, sorting and filtering actions.
 */
public class HomePage extends BasePage{

    private static final String PRODUCT_NAME_SELECTOR = "[data-test='product-name']";
    private static final String PRODUCT_CARDS_SELECTOR = "a[data-test^='product-']";
    private static final String NEXT_PAGE_BUTTON_SELECTOR = "[data-test='pagination-next']";

    @FindBy (css = "[data-test='product-price']")
    private List<WebElement> productPrice;

    @FindBy (css = "[data-test='sort']")
    private WebElement sortList;

    @FindBy (css = "[data-test='search-query']")
    private WebElement searchQuery;

    @FindBy (css = "[data-test='search-submit']")
    private WebElement searchSubmit;

    @FindBy (css = "[data-test='no-results']")
    private WebElement noSearchResults;

    @FindBy (css = PRODUCT_NAME_SELECTOR)
    private List<WebElement> productTitle;

    @FindBy (css = PRODUCT_CARDS_SELECTOR)
    private List<WebElement> productCards;

    @FindBy(css = NEXT_PAGE_BUTTON_SELECTOR)
    private WebElement nextPageButton;

    @FindBy(css = "[data-test='pagination-prev']")
    private WebElement previousPageButton;

    @FindBy(css = ".pagination .page-item.active .page-link")
    private WebElement activePage;

    @FindBy(xpath = "//*[@data-test='pagination-next']/parent::li")
    private WebElement nextPageItem;

    @FindBy(xpath = "//*[@data-test='pagination-prev']/parent::li")
    private WebElement previousPageItem;

    private By outOfStockProduct = By.cssSelector("[data-test='out-of-stock']");

    private By ecoBadge = By.cssSelector("[data-test='eco-badge']");
    private final By productNameLocator = By.cssSelector(PRODUCT_NAME_SELECTOR);
    private final By nextPageButtonLocator = By.cssSelector(NEXT_PAGE_BUTTON_SELECTOR);

    private By sortingCompleted = By.cssSelector("[data-test='sorting_completed']");
    private final By searchCompleted = By.cssSelector("[data-test='search_completed']");

    private final By productCardsLocator = By.cssSelector(PRODUCT_CARDS_SELECTOR);

    public FilterComponent filter;
    public HeaderComponent header;

    public HomePage(WebDriver driver) {
        super(driver);
        filter = new FilterComponent(driver);
        header = new HeaderComponent(driver);
        verifyPage();
    }

    /**
     * Returns list of product prices converted to Double values.
     *
     * @return list of prices
     */
    public List<Double> getProductPrices(){
        List<Double> prices = new ArrayList<>();
        List<String> texts = getTexts(productPrice);
        for (String text : texts) {
            String priceValue = text.replace("$", "").trim();
            prices.add(Double.parseDouble(priceValue));
        }
        return prices;
    }

    @Step("Sort products by: {option}")
    public void sortBy(String option){
        selectByValue(sortList, option);
        waitForPresence(sortingCompleted);
    }

    public String getSelectedSortOption() {
        return getValue(sortList);
    }

    public List<String> getProductTitles(){
        List<String> elements = getTexts(productTitle);
        return elements.stream().map(String::toLowerCase).toList();
    }

    @Step("Search for products: {query}")
    public void searchForProducts(String query){
        enterText(searchQuery, query);
        click(searchSubmit);
        waitForPresence(searchCompleted);
    }

    public String getNoSearchResultsMessage(){
        return getText(noSearchResults);
    }

    public void waitForNoResultsMessageToDisappear(){
        waitForInvisibility(noSearchResults);
    }

    public int getProductCardCount(){
        return productCards.size();
    }

    public void waitForProductCardCount(int expectedCount){
        waitForNumberOfElements(productCardsLocator, expectedCount);
    }

    public int getActivePageNumber() {
        return Integer.parseInt(getText(activePage));
    }

    public boolean isNextPageEnabled() {
        return !nextPageItem.getDomAttribute("class").contains("disabled");
    }

    public boolean isPreviousPageEnabled() {
        return !previousPageItem.getDomAttribute("class").contains("disabled");
    }

    public List<String> getProductLinks() {
        List<String> productLinks = new ArrayList<>();
        for (WebElement product : productCards) {
            productLinks.add(product.getDomAttribute("href"));
        }
        return productLinks;
    }

    @Step("Go to the next page")
    public void goToNextPage() {
        changePage(nextPageButton, getActivePageNumber() + 1);
    }

    @Step("Go to the previous page")
    public void goToPreviousPage() {
        changePage(previousPageButton, getActivePageNumber() - 1);
    }

    @Step("Go to page {0}")
    public void goToPage(int pageNumber) {
        By pageButton = By.cssSelector(".pagination [aria-label='Page-" + pageNumber + "']");
        changePage(wait.until(ExpectedConditions.elementToBeClickable(pageButton)), pageNumber);
    }

    private void changePage(WebElement button, int expectedPage) {
        String firstProductLink = productCards.get(0).getAttribute("href");
        click(button);

        wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.domPropertyToBe(activePage, "textContent", String.valueOf(expectedPage))));
        wait.until(ExpectedConditions.refreshed(ExpectedConditions.not(
                ExpectedConditions.attributeToBe(productCardsLocator, "href", firstProductLink))));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productCardsLocator));
    }

    /**
     * Opens first product that is not marked as out of stock.
     *
     * @return ProductPage
     * @throws RuntimeException when no products are available
     */
    @Step("Open first available product")
    public ProductPage openFirstAvailableProduct() {
        waitForVisibility(productCards);
        for (WebElement product : productCards) {
            List<WebElement> outOfStock = product.findElements(outOfStockProduct);
            if (outOfStock.isEmpty()) {
                click(product);
                return new ProductPage(driver);
            }
        }
        throw new RuntimeException("No available products found");
    }

    /**
     * Searches the current and following pages for an available product without an eco badge.
     *
     * @return ProductPage, or null when no matching product is listed
     */
    @Step("Open first available product without an eco badge")
    public ProductPage openFirstAvailableProductWithoutEcoBadge() {
        return openProductWithoutEcoBadgeAcrossPages(Set.of());
    }

    @Step("Open first available product without an eco badge, excluding: {excludedProductNames}")
    public ProductPage openFirstAvailableProductWithoutEcoBadge(Set<String> excludedProductNames) {
        return openProductWithoutEcoBadgeAcrossPages(excludedProductNames);
    }

    private ProductPage openProductWithoutEcoBadgeAcrossPages(Set<String> excludedProductNames) {
        ProductPage product = openProductOnCurrentPageWithoutEcoBadge(excludedProductNames);
        while (product == null && !driver.findElements(nextPageButtonLocator).isEmpty() && isNextPageEnabled()) {
            goToNextPage();
            product = openProductOnCurrentPageWithoutEcoBadge(excludedProductNames);
        }
        return product;
    }

    private ProductPage openProductOnCurrentPageWithoutEcoBadge(Set<String> excludedProductNames) {
        waitForVisibility(productCards);
        for (WebElement product : productCards) {
            List<WebElement> outOfStock = product.findElements(outOfStockProduct);
            List<WebElement> ecoBadges = product.findElements(ecoBadge);
            if (!outOfStock.isEmpty() || !ecoBadges.isEmpty()) {
                continue;
            }

            String productName = getText(product.findElement(productNameLocator)).trim();
            if (excludedProductNames.contains(productName)) {
                continue;
            }

            click(product);
            return new ProductPage(driver);
        }
        return null;
    }

    protected void verifyPage(){
        waitForVisibility(sortList);
        waitForVisibility(productCardsLocator);
    }

}
