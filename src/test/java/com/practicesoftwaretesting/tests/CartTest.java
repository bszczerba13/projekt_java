package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import com.practicesoftwaretesting.data.CartProductData;
import com.practicesoftwaretesting.pages.CartPage;
import com.practicesoftwaretesting.pages.ProductPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.practicesoftwaretesting.utils.Constants.CART_LINE_PRICE_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_PRICE_TOLERANCE;
import static com.practicesoftwaretesting.utils.Constants.CART_PRODUCT_NAME_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_PRODUCT_NAMES_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_PRODUCT_PRICE_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_PRODUCT_QUANTITY_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_QUANTITY_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_ROW_COUNT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CART_TOTAL_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.DIFFERENT_CART_PRODUCT_COUNT;
import static com.practicesoftwaretesting.utils.Constants.DUPLICATE_CART_PRODUCT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.EMPTY_CART_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.INVALID_CART_PRODUCT_COUNT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.NOT_ENOUGH_AVAILABLE_PRODUCTS_MESSAGE;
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
    @Description("Verify user can add different products to the shopping cart")
    public void addDifferentProductsToCartTest(){
        Assert.assertTrue(DIFFERENT_CART_PRODUCT_COUNT > 1,
                INVALID_CART_PRODUCT_COUNT_MESSAGE + DIFFERENT_CART_PRODUCT_COUNT);

        Map<String, Double> expectedProductPrices = new LinkedHashMap<>();
        double expectedTotalPrice = 0;

        for (int i = 0; i < DIFFERENT_CART_PRODUCT_COUNT; i++) {
            if (i == 0) {
                productPage = openProductWithoutEcoDiscount();
            } else {
                homePage = productPage.header.goToHomePage();
                productPage = openProductWithoutEcoDiscount(expectedProductPrices.keySet(),
                        DIFFERENT_CART_PRODUCT_COUNT);
            }

            String productName = productPage.getProductName().trim();
            Double productPrice = productPage.getProductPrice();
            Assert.assertFalse(expectedProductPrices.containsKey(productName),
                    DUPLICATE_CART_PRODUCT_MESSAGE + productName);
            expectedProductPrices.put(productName, productPrice);
            expectedTotalPrice += productPrice;

            productPage.addProductToCart();
            productPage.header.waitForCartQuantity(i + 1);
        }

        Assert.assertEquals(productPage.header.getCartQuantity(),
                Integer.valueOf(DIFFERENT_CART_PRODUCT_COUNT), CART_QUANTITY_MESSAGE);

        cartPage = productPage.header.goToCart();
        cartPage.waitForProductRowCount(DIFFERENT_CART_PRODUCT_COUNT);
        List<CartProductData> cartProducts = cartPage.getCartProducts();
        Assert.assertEquals(cartProducts.size(), DIFFERENT_CART_PRODUCT_COUNT, CART_ROW_COUNT_MESSAGE);

        Set<String> actualProductNames = new HashSet<>();
        for (CartProductData product : cartProducts) {
            actualProductNames.add(product.productName);
        }
        Assert.assertEquals(actualProductNames, expectedProductPrices.keySet(), CART_PRODUCT_NAMES_MESSAGE);

        for (CartProductData product : cartProducts) {
            assertCartProduct(product, expectedProductPrices.get(product.productName));
        }

        Assert.assertEquals(cartPage.getCartTotalPrice().doubleValue(), expectedTotalPrice,
                CART_PRICE_TOLERANCE, CART_TOTAL_MESSAGE);
    }

    private void assertCartProduct(CartProductData product, Double expectedPrice){
        Assert.assertEquals(product.quantity, Integer.valueOf(1),
                CART_PRODUCT_QUANTITY_MESSAGE + product.productName);
        Assert.assertEquals(product.productPrice, expectedPrice,
                CART_PRODUCT_PRICE_MESSAGE + product.productName);
        Assert.assertEquals(product.linePrice, expectedPrice,
                CART_LINE_PRICE_MESSAGE + product.productName);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify adding the same product twice creates one cart row with two units and persists after refresh")
    public void addSameProductTwiceTest(){
        productPage = openProductWithoutEcoDiscount();
        String productName = productPage.getProductName().trim();
        Double productPrice = productPage.getProductPrice();

        productPage.addProductToCart();
        productPage.header.waitForCartQuantity(1);
        productPage.addProductToCart();
        productPage.header.waitForCartQuantity(2);

        cartPage = productPage.header.goToCart();
        assertSingleProductInCart(productName, productPrice, 2);
        cartPage.refresh();
        assertSingleProductInCart(productName, productPrice, 2);
    }

    private void assertSingleProductInCart(String expectedProductName, Double expectedProductPrice,
                                           int expectedQuantity){
        cartPage.header.waitForCartQuantity(expectedQuantity);
        Assert.assertEquals(cartPage.header.getCartQuantity(), Integer.valueOf(expectedQuantity),
                CART_QUANTITY_MESSAGE);
        cartPage.waitForProductRowCount(1);
        List<CartProductData> cartProducts = cartPage.getCartProducts();
        Assert.assertEquals(cartProducts.size(), 1, CART_ROW_COUNT_MESSAGE);

        CartProductData product = cartProducts.getFirst();
        double expectedTotalPrice = expectedProductPrice * expectedQuantity;
        Assert.assertEquals(product.productName, expectedProductName, CART_PRODUCT_NAME_MESSAGE);
        Assert.assertEquals(product.quantity, Integer.valueOf(expectedQuantity),
                CART_PRODUCT_QUANTITY_MESSAGE + expectedProductName);
        Assert.assertEquals(product.productPrice, expectedProductPrice,
                CART_PRODUCT_PRICE_MESSAGE + expectedProductName);
        Assert.assertEquals(product.linePrice.doubleValue(), expectedTotalPrice,
                CART_PRICE_TOLERANCE, CART_LINE_PRICE_MESSAGE + expectedProductName);
        Assert.assertEquals(cartPage.getCartTotalPrice().doubleValue(), expectedTotalPrice,
                CART_PRICE_TOLERANCE, CART_TOTAL_MESSAGE);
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
    @Description("Verify removing one of two products updates the cart and persists after refresh")
    public void removeOneOfTwoProductsTest(){
        productPage = openProductWithoutEcoDiscount();
        String firstProductName = productPage.getProductName().trim();
        Double firstProductPrice = productPage.getProductPrice();
        productPage.addProductToCart();
        productPage.header.waitForCartQuantity(1);

        homePage = productPage.header.goToHomePage();
        productPage = openProductWithoutEcoDiscount(Set.of(firstProductName), 2);
        String secondProductName = productPage.getProductName().trim();
        productPage.addProductToCart();
        productPage.header.waitForCartQuantity(2);

        cartPage = productPage.header.goToCart();
        cartPage.waitForProductRowCount(2);
        Assert.assertEquals(cartPage.getProductRowCount(), 2, CART_ROW_COUNT_MESSAGE);
        cartPage.removeProduct(secondProductName);

        assertSingleProductInCart(firstProductName, firstProductPrice, 1);
        cartPage.refresh();
        assertSingleProductInCart(firstProductName, firstProductPrice, 1);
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

    private ProductPage openProductWithoutEcoDiscount(Set<String> excludedProductNames, int requiredProductCount){
        ProductPage selectedProduct = homePage.openFirstAvailableProductWithoutEcoBadge(excludedProductNames);
        if (selectedProduct == null) {
            throw new SkipException(String.format(NOT_ENOUGH_AVAILABLE_PRODUCTS_MESSAGE,
                    requiredProductCount, excludedProductNames.size()));
        }
        return selectedProduct;
    }
}
