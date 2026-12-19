package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.practicesoftwaretesting.utils.Constants.ACTIVE_PAGE_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CATALOG_PAGE_COUNT;
import static com.practicesoftwaretesting.utils.Constants.CATEGORY_SELECTED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.DUPLICATE_PRODUCT_LINK_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.EMPTY_PRODUCT_LINK_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.EXPECTED_UNIQUE_PRODUCTS;
import static com.practicesoftwaretesting.utils.Constants.HAND_TOOLS_CATEGORY;
import static com.practicesoftwaretesting.utils.Constants.HAND_TOOLS_PAGE_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.LAST_PAGE_PRODUCTS_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.MISSING_PRODUCT_LINK_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.NEXT_PAGE_DISABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.NEXT_PAGE_ENABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PAGE_PRICE_BOUNDARY_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PREVIOUS_PAGE_DISABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PREVIOUS_PAGE_ENABLED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PRICE_ORDER_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PRODUCTS_PER_PAGE;
import static com.practicesoftwaretesting.utils.Constants.PRODUCT_COUNT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.REPEATED_PRODUCT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.RESTORED_FIRST_PAGE_PRODUCTS_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.SELECTED_SORT_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.SORT_PRICE_ASC;
import static com.practicesoftwaretesting.utils.Constants.UNIQUE_PRODUCT_COUNT_MESSAGE;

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

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify products and navigation buttons after selecting the last page by number")
    public void navigateToLastPageTest() {
        List<String> expectedProducts = List.of(
                "washers", "drawer tool cabinet", "tool cabinet",
                "leather toolbelt", "sheet sander", "belt sander",
                "circular saw", "cordless drill 24v", "cordless drill 12v");

        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
        homePage.goToPage(CATALOG_PAGE_COUNT);
        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);

        Assert.assertEquals(homePage.getActivePageNumber(), CATALOG_PAGE_COUNT, ACTIVE_PAGE_MESSAGE);
        Assert.assertFalse(homePage.isNextPageEnabled(), NEXT_PAGE_DISABLED_MESSAGE);
        Assert.assertTrue(homePage.isPreviousPageEnabled(), PREVIOUS_PAGE_ENABLED_MESSAGE);
        Assert.assertEqualsNoOrder(homePage.getProductTitles().toArray(), expectedProducts.toArray(),
                LAST_PAGE_PRODUCTS_MESSAGE);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify the number of products per page and unique product links across all catalog pages")
    public void verifyProductsAcrossAllPagesTest() {
        Set<String> uniqueProductLinks = new HashSet<>();

        for (int page = 1; page <= CATALOG_PAGE_COUNT; page++) {
            homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
            Assert.assertEquals(homePage.getActivePageNumber(), page, ACTIVE_PAGE_MESSAGE);

            List<String> pageProductLinks = homePage.getProductLinks();
            Assert.assertEquals(pageProductLinks.size(), PRODUCTS_PER_PAGE, PRODUCT_COUNT_MESSAGE + page);

            for (String productLink : pageProductLinks) {
                Assert.assertNotNull(productLink, MISSING_PRODUCT_LINK_MESSAGE + page);
                Assert.assertFalse(productLink.isBlank(), EMPTY_PRODUCT_LINK_MESSAGE + page);
                boolean isNewProduct = uniqueProductLinks.add(productLink);
                Assert.assertTrue(isNewProduct, DUPLICATE_PRODUCT_LINK_MESSAGE + page + ": " + productLink);
            }

            if (page < CATALOG_PAGE_COUNT) {
                homePage.goToNextPage();
            }
        }

        Assert.assertEquals(uniqueProductLinks.size(), EXPECTED_UNIQUE_PRODUCTS, UNIQUE_PRODUCT_COUNT_MESSAGE);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify the Hand Tools filter and products on the third page of filtered results")
    public void paginateFilteredProductsTest() {
        List<String> expectedProducts = List.of(
                "chisels set", "wood carving chisels", "swiss woodcarving chisels",
                "tape measure 7.5m", "measuring tape", "tape measure 5m", "square ruler");

        homePage.filter.filterByCategory(HAND_TOOLS_CATEGORY);
        homePage.goToPage(3);
        homePage.waitForProductCardCount(expectedProducts.size());

        Assert.assertTrue(homePage.filter.isCategorySelected(HAND_TOOLS_CATEGORY), CATEGORY_SELECTED_MESSAGE);
        Assert.assertEquals(homePage.getActivePageNumber(), 3, ACTIVE_PAGE_MESSAGE);
        Assert.assertFalse(homePage.isNextPageEnabled(), NEXT_PAGE_DISABLED_MESSAGE);
        Assert.assertEqualsNoOrder(homePage.getProductTitles().toArray(), expectedProducts.toArray(),
                HAND_TOOLS_PAGE_MESSAGE);
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify ascending price sorting is preserved when navigating from page 1 to page 2")
    public void maintainPriceSortingAcrossPagesTest() {
        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
        Assert.assertEquals(homePage.getActivePageNumber(), 1, ACTIVE_PAGE_MESSAGE);
        homePage.sortBy(SORT_PRICE_ASC);
        List<Double> firstPagePrices = verifyAscendingPricesOnPage(1);

        homePage.goToNextPage();
        List<Double> secondPagePrices = verifyAscendingPricesOnPage(2);

        Assert.assertTrue(firstPagePrices.getLast() <= secondPagePrices.getFirst(),
                PAGE_PRICE_BOUNDARY_MESSAGE);
    }

    private List<Double> verifyAscendingPricesOnPage(int pageNumber) {
        homePage.waitForProductCardCount(PRODUCTS_PER_PAGE);
        Assert.assertEquals(homePage.getActivePageNumber(), pageNumber, ACTIVE_PAGE_MESSAGE);
        Assert.assertEquals(homePage.getSelectedSortOption(), SORT_PRICE_ASC, SELECTED_SORT_MESSAGE + pageNumber);

        List<Double> prices = homePage.getProductPrices();
        Assert.assertEquals(prices.size(), PRODUCTS_PER_PAGE, PRODUCT_COUNT_MESSAGE + pageNumber);
        List<Double> expectedPrices = new ArrayList<>(prices);
        Collections.sort(expectedPrices);
        Assert.assertEquals(prices, expectedPrices, PRICE_ORDER_MESSAGE + pageNumber);
        return prices;
    }
}
