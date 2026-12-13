package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static com.practicesoftwaretesting.utils.Constants.BRAND_DESELECTED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.CATEGORY_SELECTED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.FILTERED_PRODUCTS_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.FORGEFLEX_BRAND;
import static com.practicesoftwaretesting.utils.Constants.FORGEFLEX_PLIERS;
import static com.practicesoftwaretesting.utils.Constants.MIGHTYCRAFT_BRAND;
import static com.practicesoftwaretesting.utils.Constants.MIGHTYCRAFT_PLIERS;
import static com.practicesoftwaretesting.utils.Constants.NO_SEARCH_RESULTS_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PLIERS_CATEGORY;
import static com.practicesoftwaretesting.utils.Constants.RESTORED_PRODUCTS_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.WRENCH_CATEGORY;

@Epic("Catalog")
@Feature("Products filtering")
public class FilteringTest extends BaseTest {

    @Test
    @Severity(SeverityLevel.MINOR)
    @Description("Verify products can be filtered by category")
    public void filteringByCategoryTest(){
        String category = "Hammer";
        homePage.filter.filterByCategory(category);
        List<String> productTitles = homePage.getProductTitles();
        for (String title : productTitles){
            Assert.assertTrue(title.contains(category.toLowerCase()));
        }
    }

    @DataProvider
    public Object[][] pliersByBrand(){
        return new Object[][] {
                {FORGEFLEX_BRAND, FORGEFLEX_PLIERS},
                {MIGHTYCRAFT_BRAND, MIGHTYCRAFT_PLIERS}
        };
    }

    @Test(dataProvider = "pliersByBrand")
    @Description("Verify that category and brand filters return all matching products")
    public void filterByCategoryAndBrandTest(String brand, List<String> expectedProducts){
        homePage.filter.filterByCategory(PLIERS_CATEGORY);
        homePage.filter.selectBrand(brand);
        homePage.waitForProductCardCount(expectedProducts.size());
        Assert.assertEqualsNoOrder(homePage.getProductTitles().toArray(), expectedProducts.toArray(),
                FILTERED_PRODUCTS_MESSAGE + brand);
    }

    @Test
    @Description("Verify that a category and brand without matching products show an empty catalog")
    public void filterByCategoryAndBrandWithoutResultsTest(){
        homePage.filter.filterByCategory(WRENCH_CATEGORY);
        homePage.filter.selectBrand(MIGHTYCRAFT_BRAND);
        Assert.assertEquals(homePage.getNoSearchResultsMessage(), NO_SEARCH_RESULTS_MESSAGE);
        Assert.assertEquals(homePage.getProductCardCount(), 0);
    }

    @Test
    @Description("Verify that removing the brand restores all products in the selected category")
    public void removeBrandFilterTest(){
        homePage.filter.filterByCategory(PLIERS_CATEGORY);
        List<String> categoryProducts = homePage.getProductTitles();
        Assert.assertEquals(categoryProducts.size(), FORGEFLEX_PLIERS.size() + MIGHTYCRAFT_PLIERS.size());

        homePage.filter.selectBrand(MIGHTYCRAFT_BRAND);
        homePage.waitForProductCardCount(MIGHTYCRAFT_PLIERS.size());
        Assert.assertEqualsNoOrder(homePage.getProductTitles().toArray(), MIGHTYCRAFT_PLIERS.toArray(),
                FILTERED_PRODUCTS_MESSAGE + MIGHTYCRAFT_BRAND);

        homePage.filter.deselectBrand(MIGHTYCRAFT_BRAND);
        homePage.waitForProductCardCount(categoryProducts.size());
        Assert.assertEqualsNoOrder(homePage.getProductTitles().toArray(), categoryProducts.toArray(),
                RESTORED_PRODUCTS_MESSAGE);
        Assert.assertTrue(homePage.filter.isCategorySelected(PLIERS_CATEGORY), CATEGORY_SELECTED_MESSAGE);
        Assert.assertFalse(homePage.filter.isBrandSelected(MIGHTYCRAFT_BRAND), BRAND_DESELECTED_MESSAGE);
    }
}
