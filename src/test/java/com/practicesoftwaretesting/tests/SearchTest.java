package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Locale;

import static com.practicesoftwaretesting.utils.Constants.NO_SEARCH_RESULTS_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.SEARCH_PRODUCT_QUERY;
import static com.practicesoftwaretesting.utils.Constants.SEARCH_WITHOUT_MATCHES_QUERY;

@Epic("Catalog")
@Feature("Product search")
public class SearchTest extends BaseTest {

    @Test
    @Description("Verify that searching for a known product returns the expected product")
    public void searchForExistingProductTest(){
        homePage.searchForProducts(SEARCH_PRODUCT_QUERY);
        Assert.assertEquals(homePage.getProductTitles(), List.of(SEARCH_PRODUCT_QUERY.toLowerCase(Locale.ROOT)));
    }

    @Test
    @Description("Verify that a search without matches shows an empty catalog")
    public void searchWithoutMatchesTest(){
        homePage.searchForProducts(SEARCH_WITHOUT_MATCHES_QUERY);
        Assert.assertEquals(homePage.getNoSearchResultsMessage(), NO_SEARCH_RESULTS_MESSAGE);
        Assert.assertEquals(homePage.getProductCardCount(), 0);
    }
}
