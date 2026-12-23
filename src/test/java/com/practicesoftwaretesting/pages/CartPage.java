package com.practicesoftwaretesting.pages;

import com.practicesoftwaretesting.data.CartProductData;
import com.practicesoftwaretesting.pages.components.HeaderComponent;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

import static com.practicesoftwaretesting.utils.Constants.PRODUCT_NOT_FOUND_IN_CART_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PRODUCT_QUANTITY_UPDATED_MESSAGE;

public class CartPage extends BasePage{

    private static final String PRODUCT_TITLE_SELECTOR = "[data-test='product-title']";
    private static final String PRODUCT_QUANTITY_SELECTOR = "[data-test='product-quantity']";
    private static final String PRODUCT_PRICE_SELECTOR = "[data-test='product-price']";
    private static final String LINE_PRICE_SELECTOR = "[data-test='line-price']";
    private static final String REMOVE_PRODUCT_SELECTOR = "a.btn-danger";

    private final By productRowsLocator = By.cssSelector("app-cart table > tbody > tr:not(:has(> td[data-test^='cart-']))");
    private final By productTitleLocator = By.cssSelector(PRODUCT_TITLE_SELECTOR);
    private final By productQuantityLocator = By.cssSelector(PRODUCT_QUANTITY_SELECTOR);
    private final By productPriceLocator = By.cssSelector(PRODUCT_PRICE_SELECTOR);
    private final By linePriceLocator = By.cssSelector(LINE_PRICE_SELECTOR);
    private final By removeProductLocator = By.cssSelector(REMOVE_PRODUCT_SELECTOR);

    @FindBy (css = PRODUCT_TITLE_SELECTOR)
    private WebElement cartProductName;

    @FindBy (css = "[data-test='cart-total']")
    private WebElement cartTotalPrice;

    @FindBy (css = PRODUCT_QUANTITY_SELECTOR)
    private WebElement productQuantity;

    @FindBy (css = PRODUCT_PRICE_SELECTOR)
    private WebElement productPrice;

    @FindBy (css = LINE_PRICE_SELECTOR)
    private WebElement linePrice;

    @FindBy (css = REMOVE_PRODUCT_SELECTOR)
    private WebElement removeProductButton;

    @FindBy (css = "p.ng-star-inserted")
    private WebElement emptyCartInfo;

    @FindBy (css = "[data-test='proceed-1']")
    private WebElement proceedToCheckoutButtonCartStep;

    public HeaderComponent header;

    public CartPage(WebDriver driver){
        super(driver);
        verifyPage();
        header = new HeaderComponent(driver);
    }

    public String getCartProductName(){
        return getText(cartProductName).trim();
    }

    public void waitForProductRowCount(int expectedCount){
        waitForNumberOfElements(productRowsLocator, expectedCount);
    }

    public int getProductRowCount(){
        return driver.findElements(productRowsLocator).size();
    }

    private WebElement findProductRow(String productName){
        for (WebElement row : driver.findElements(productRowsLocator)) {
            String currentProductName = getText(row.findElement(productTitleLocator)).trim();
            if (currentProductName.equals(productName)) {
                return row;
            }
        }
        throw new NoSuchElementException(PRODUCT_NOT_FOUND_IN_CART_MESSAGE + productName);
    }

    public List<CartProductData> getCartProducts(){
        List<CartProductData> products = new ArrayList<>();
        List<WebElement> rows = driver.findElements(productRowsLocator);

        for (WebElement row : rows) {
            CartProductData product = new CartProductData();
            product.productName = getText(row.findElement(productTitleLocator)).trim();
            product.quantity = Integer.parseInt(getValue(row.findElement(productQuantityLocator)));
            String productPriceText = getText(row.findElement(productPriceLocator));
            String linePriceText = getText(row.findElement(linePriceLocator));
            product.productPrice = Double.parseDouble(productPriceText.replace("$", "").trim());
            product.linePrice = Double.parseDouble(linePriceText.replace("$", "").trim());
            products.add(product);
        }
        return products;
    }

    public Double getCartTotalPrice(){
        return Double.parseDouble(getText(cartTotalPrice).replace("$", "").replace(",", "").trim());
    }

    public Integer getProductQuantity(){
        return Integer.parseInt(getValue(productQuantity));
    }

    public Double getProductPrice(){
        return Double.parseDouble(getText(productPrice).replace("$", "").trim());
    }

    public Double getLinePrice(){
        return Double.parseDouble(getText(linePrice).replace("$", "").trim());
    }

    @Step("Change product quantity to: {quantity}")
    public void changeProductQuantity(int quantity){
        WebElement quantityInput = waitForClickable(productQuantity);
        quantityInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        quantityInput.sendKeys(String.valueOf(quantity));
        quantityInput.sendKeys(Keys.TAB);
        By quantityUpdatedMessage = By.xpath("//*[contains(@class, 'toast-message') and normalize-space()='"
                + PRODUCT_QUANTITY_UPDATED_MESSAGE + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(quantityUpdatedMessage));
    }

    @Step("Refresh shopping cart")
    public void refresh(){
        driver.navigate().refresh();
        verifyPage();
    }

    @Step("Remove product from shopping cart")
    public void removeProduct(){
        click(removeProductButton);
    }

    @Step("Remove product from shopping cart: {productName}")
    public void removeProduct(String productName){
        WebElement row = findProductRow(productName);
        click(row.findElement(removeProductLocator));
    }

    public String getEmptyCartInfo(){
        return getText(emptyCartInfo);
    }

    @Step("Proceed to checkout")
    public CheckoutPage goToCheckout(){
        click(proceedToCheckoutButtonCartStep);
        return new CheckoutPage(driver);
    }

    protected void verifyPage(){
        waitForVisibility(cartProductName);
    }
}
