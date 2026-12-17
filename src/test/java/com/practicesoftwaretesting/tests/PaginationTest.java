package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static com.practicesoftwaretesting.utils.Constants.ACTIVE_PAGE_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.NEXT_PAGE_ENABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PREVIOUS_PAGE_DISABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PREVIOUS_PAGE_ENABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PRODUCTS_PER_PAGE;
import static com.practicesoftwaretesting.utils.Constants.PRODUCT_COUNT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.REPEATED_PRODUCT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.RESTORED_FIRST_PAGE_PRODUCTS_MESSAGE;

@Epic("Catalog")
@Feature("Pagination")
public class PaginationTest extends BaseTest {

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify navigation between product pages using Next and Previous buttons")
    public void navigateUsingNextAndPreviousTest() {
        // Verify the first page
        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
        Assert.assertEquals(homePage.getActivePageNumber(), 1, ACTIVE_PAGE_MESSAGE);
        Assert.assertFalse(homePage.isPreviousPageEnabled(), PREVIOUS_PAGE_DISABLED_MESSAGE);
        Assert.assertTrue(homePage.isNextPageEnabled(), NEXT_PAGE_ENABLED_MESSAGE);

        List<String> firstPageProducts = homePage.getProductLinks();
        Assert.assertEquals(firstPageProducts.size(), PRODUCTS_PER_PAGE, PRODUCT_COUNT_MESSAGE + 1);

        // Navigate to the second page
        homePage.goToNextPage();
        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
        Assert.assertEquals(homePage.getActivePageNumber(), 2, ACTIVE_PAGE_MESSAGE);
        Assert.assertTrue(homePage.isPreviousPageEnabled(), PREVIOUS_PAGE_ENABLED_MESSAGE);
        Assert.assertTrue(homePage.isNextPageEnabled(), NEXT_PAGE_ENABLED_MESSAGE);

        List<String> secondPageProducts = homePage.getProductLinks();
        Assert.assertEquals(secondPageProducts.size(), PRODUCTS_PER_PAGE, PRODUCT_COUNT_MESSAGE + 2);
        for (String productLink : secondPageProducts) {
            Assert.assertFalse(firstPageProducts.contains(productLink), REPEATED_PRODUCT_MESSAGE + productLink);
        }

        // Return to the first page
        homePage.goToPreviousPage();
        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
        Assert.assertEquals(homePage.getActivePageNumber(), 1, ACTIVE_PAGE_MESSAGE);
        Assert.assertFalse(homePage.isPreviousPageEnabled(), PREVIOUS_PAGE_DISABLED_MESSAGE);
        Assert.assertTrue(homePage.isNextPageEnabled(), NEXT_PAGE_ENABLED_MESSAGE);
        Assert.assertEquals(homePage.getProductLinks(), firstPageProducts, RESTORED_FIRST_PAGE_PRODUCTS_MESSAGE);
    }
}
