package com.practicesoftwaretesting.pages.components;

import com.practicesoftwaretesting.pages.BasePage;
import com.practicesoftwaretesting.pages.CartPage;
import com.practicesoftwaretesting.pages.HomePage;
import com.practicesoftwaretesting.pages.LoginPage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Header component with navigation actions and cart operations.
 */
public class HeaderComponent extends BasePage {

    private static final String CART_QUANTITY_SELECTOR = "[data-test='cart-quantity']";

    @FindBy(css = "[data-test='nav-home']")
    private WebElement homeLink;

    @FindBy(css = "[data-test='nav-sign-in']")
    private WebElement signInLink;

    @FindBy (css = "[data-test='nav-cart']")
    private WebElement cartButton;

    @FindBy (css = CART_QUANTITY_SELECTOR)
    private WebElement cartQuantity;
    private final By cartQuantityLocator = By.cssSelector(CART_QUANTITY_SELECTOR);

    @Step("Open login page")
    public LoginPage clickSignIn(){
        click(signInLink);
        return new LoginPage(driver);
    }

    public Integer getCartQuantity(){
        return Integer.parseInt(getText(cartQuantity));
    }

    public void waitForCartQuantity(int expectedQuantity){
        waitForText(cartQuantityLocator, String.valueOf(expectedQuantity));
    }

    @Step("Go to home page")
    public HomePage goToHomePage(){
        click(homeLink);
        return new HomePage(driver);
    }

    @Step("Open shopping cart")
    public CartPage goToCart() {
        click(cartButton);
        return new CartPage(driver);
    }

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }
}
