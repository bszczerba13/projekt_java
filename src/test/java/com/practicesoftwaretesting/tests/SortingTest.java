package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import static com.practicesoftwaretesting.utils.Constants.DISTINCT_PRODUCT_NAMES_REQUIRED_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.PRODUCT_NAME_SORT_ORDER_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.SORT_NAME_ASC;
import static com.practicesoftwaretesting.utils.Constants.SORT_NAME_DESC;
import static com.practicesoftwaretesting.utils.Constants.SORT_PRICE_ASC;
import static com.practicesoftwaretesting.utils.Constants.SORT_PRICE_DESC;

@Epic("Catalog")
@Feature("Products sorting")
public class SortingTest extends BaseTest {

    @DataProvider
    public Object[][] nameSortOptions(){
        return new Object[][] {
                {SORT_NAME_ASC, Comparator.<String>naturalOrder()},
                {SORT_NAME_DESC, Comparator.<String>reverseOrder()}
        };
    }

    @Test(dataProvider = "nameSortOptions")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify products can be sorted by name in both directions")
    public void sortByNameTest(String sortOption, Comparator<String> nameOrder){
        homePage.sortBy(sortOption);
        List<String> productNames = homePage.getProductTitles();
        Assert.assertTrue(new HashSet<>(productNames).size() >= 2, DISTINCT_PRODUCT_NAMES_REQUIRED_MESSAGE);

        List<String> expectedOrder = new ArrayList<>(productNames);
        expectedOrder.sort(nameOrder);
        Assert.assertEquals(productNames, expectedOrder, PRODUCT_NAME_SORT_ORDER_MESSAGE + sortOption);
    }

    @DataProvider
    public Object[][] priceSortOptions(){
        return new Object[][] {
                {SORT_PRICE_ASC, Comparator.<Double>naturalOrder()},
                {SORT_PRICE_DESC, Comparator.<Double>reverseOrder()}
        };
    }

    @Test(dataProvider = "priceSortOptions")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify products can be sorted by price in both directions")
    public void sortByPriceTest(String sortOption, Comparator<Double> priceOrder){
        homePage.sortBy(sortOption);
        List<Double> prices = homePage.getProductPrices();
        List<Double> expectedOrder = new ArrayList<>(prices);
        expectedOrder.sort(priceOrder);
        Assert.assertEquals(prices, expectedOrder);
    }
}
