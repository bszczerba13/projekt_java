package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import com.practicesoftwaretesting.pages.CartPage;
import com.practicesoftwaretesting.pages.ProductPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import static com.practicesoftwaretesting.utils.Constants.EMPTY_CART_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.NO_NON_ECO_PRODUCT_MESSAGE;

@Epic("Shopping cart")
@Feature("Cart management")
public class CartTest extends BaseTest {

    private ProductPage productPage;
    private CartPage cartPage;

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify user can add product to cart")
    public void addProductToCartTest(){
        productPage = openProductWithoutEcoDiscount();
        productPage.addProductToCart();
        Integer quantity = productPage.header.getCartQuantity();
        String productName = productPage.getProductName();
        Double productPrice = productPage.getProductPrice();
        Assert.assertEquals(quantity, 1);
        cartPage = productPage.header.goToCart();
        String cartProductName = cartPage.getCartProductName();
        Double cartTotalPrice = cartPage.getCartTotalPrice();
        Assert.assertEquals(cartProductName, productName);
        Assert.assertEquals(productPrice * quantity, cartTotalPrice);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify user can remove product from cart")
    public void removeProductFromCartTest(){
        productPage = homePage.openFirstAvailableProduct();
        productPage.addProductToCart();
        cartPage = productPage.header.goToCart();
        cartPage.removeProduct();
        Assert.assertTrue(cartPage.getEmptyCartInfo().contains(EMPTY_CART_MESSAGE));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify changing product quantity updates cart prices and persists after refresh")
    public void changeProductQuantityTest(){
        productPage = openProductWithoutEcoDiscount();
        Double productPrice = productPage.getProductPrice();
        productPage.addProductToCart();
        cartPage = productPage.header.goToCart();
        Assert.assertEquals(cartPage.getProductQuantity(), Integer.valueOf(1));
        int quantity = 2;
        Double expectedTotalPrice = productPrice * quantity;
        cartPage.changeProductQuantity(quantity);
        Assert.assertEquals(cartPage.getProductQuantity(), Integer.valueOf(quantity));
        Assert.assertEquals(cartPage.getProductPrice(), productPrice);
        Assert.assertEquals(cartPage.getLinePrice(), expectedTotalPrice);
        Assert.assertEquals(cartPage.getCartTotalPrice(), expectedTotalPrice);

        cartPage.refresh();
        Assert.assertEquals(cartPage.getProductQuantity(), Integer.valueOf(quantity));
        Assert.assertEquals(cartPage.getProductPrice(), productPrice);
        Assert.assertEquals(cartPage.getLinePrice(), expectedTotalPrice);
        Assert.assertEquals(cartPage.getCartTotalPrice(), expectedTotalPrice);
    }

    private ProductPage openProductWithoutEcoDiscount(){
        ProductPage selectedProduct = homePage.openFirstAvailableProductWithoutEcoBadge();
        if (selectedProduct == null){
            throw new SkipException(NO_NON_ECO_PRODUCT_MESSAGE);
        }
        return selectedProduct;
    }
}
