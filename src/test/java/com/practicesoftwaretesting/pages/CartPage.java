package com.practicesoftwaretesting.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static com.practicesoftwaretesting.utils.Constants.PRODUCT_QUANTITY_UPDATED_MESSAGE;

public class CartPage extends BasePage{

    @FindBy (css = "[data-test='product-title']")
    private WebElement cartProductName;

    @FindBy (css = "[data-test='cart-total']")
    private WebElement cartTotalPrice;

    @FindBy (css = "[data-test='product-quantity']")
    private WebElement productQuantity;

    @FindBy (css = "[data-test='product-price']")
    private WebElement productPrice;

    @FindBy (css = "[data-test='line-price']")
    private WebElement linePrice;

    @FindBy (css = "a.btn-danger")
    private WebElement removeProductButton;

    @FindBy (css = "p.ng-star-inserted")
    private WebElement emptyCartInfo;

    @FindBy (css = "[data-test='proceed-1']")
    private WebElement proceedToCheckoutButtonCartStep;

    public CartPage(WebDriver driver){
        super(driver);
        verifyPage();
    }

    public String getCartProductName(){
        return getText(cartProductName).trim();
    }

    public Double getCartTotalPrice(){
        return Double.parseDouble(getText(cartTotalPrice).replace("$", "").trim());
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
