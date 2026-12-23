package com.practicesoftwaretesting.utils;

import java.util.List;
import java.util.Locale;

/**
 * Utility class containing project constants.
 */
public final class Constants {

    private Constants(){
        throw new UnsupportedOperationException("Utility class");
    }

    // Timeouts
    public static final long DEFAULT_TIMEOUT = 10;
    public static final long QUICK_TIMEOUT = 2;

    // Validation messages
    public static final String EMPTY_CART_MESSAGE = "The cart is empty";
    public static final String PAYMENT_SUCCESS_MESSAGE = "success";
    public static final String ORDER_CONFIRMATION_MESSAGE = "your invoice number";
    public static final String INVALID_LOGIN_MESSAGE = "Invalid email or password";
    public static final String MISSING_EMAIL_MESSAGE = "Email is required";
    public static final String PRODUCT_QUANTITY_UPDATED_MESSAGE = "Product quantity updated.";

    // Assertion messages
    public static final String EMPTY_INVOICE_NUMBER_MESSAGE = "Invoice number should not be empty";

    // Test data availability messages
    public static final String NO_NON_ECO_PRODUCT_MESSAGE = "No available product without an eco badge found in the catalog";
    public static final String NOT_ENOUGH_AVAILABLE_PRODUCTS_MESSAGE =
            "Not enough distinct available products without an eco badge in the catalog. Required %d, found %d.";

    // Shopping cart
    public static final int DIFFERENT_CART_PRODUCT_COUNT = 2;
    public static final String INVALID_CART_PRODUCT_COUNT_MESSAGE =
            "DIFFERENT_CART_PRODUCT_COUNT must be greater than 1. Configured value: ";
    public static final String DUPLICATE_CART_PRODUCT_MESSAGE = "Product already selected: ";
    public static final double CART_PRICE_TOLERANCE = 0.001;
    public static final String CART_QUANTITY_MESSAGE = "Unexpected number of items in the cart";
    public static final String CART_ROW_COUNT_MESSAGE = "Unexpected number of product rows in the cart";
    public static final String CART_PRODUCT_NAME_MESSAGE = "Unexpected product name in the cart";
    public static final String CART_PRODUCT_NAMES_MESSAGE = "Unexpected set of products in the cart";
    public static final String CART_PRODUCT_QUANTITY_MESSAGE = "Unexpected cart quantity for ";
    public static final String CART_PRODUCT_PRICE_MESSAGE = "Unexpected unit price for ";
    public static final String CART_LINE_PRICE_MESSAGE = "Unexpected line price for ";
    public static final String CART_TOTAL_MESSAGE = "Unexpected cart total";
    public static final String PRODUCT_NOT_FOUND_IN_CART_MESSAGE = "Product not found in cart: ";

    // User roles
    public static final String ADMIN_ROLE = "admin";
    public static final String USER_ROLE = "user";

    // Account page titles
    public static final String ADMIN_PAGE_TITLE = "Sales over the years";
    public static final String USER_PAGE_TITLE = "My account";

    // Payment methods
    public static final String CREDIT_CARD = "credit-card";

    // Pagination
    public static final String HAND_TOOLS_PAGE_MESSAGE = "Unexpected Hand Tools products on page 3";
    public static final int PRODUCTS_PER_PAGE = 9;
    public static final int CATALOG_PAGE_COUNT = 5;
    public static final int EXPECTED_UNIQUE_PRODUCTS = 45;
    public static final String MISSING_PRODUCT_LINK_MESSAGE = "Missing product href on page ";
    public static final String EMPTY_PRODUCT_LINK_MESSAGE = "Blank product href on page ";
    public static final String DUPLICATE_PRODUCT_LINK_MESSAGE = "Duplicate product link on page ";
    public static final String UNIQUE_PRODUCT_COUNT_MESSAGE = "Unexpected number of unique product links";
    public static final String ACTIVE_PAGE_MESSAGE = "Unexpected active page number";
    public static final String LAST_PAGE_PRODUCTS_MESSAGE = "Unexpected products on the last page";
    public static final String NEXT_PAGE_DISABLED_MESSAGE = "Next page button should be disabled";
    public static final String NEXT_PAGE_ENABLED_MESSAGE = "Next page button should be enabled";
    public static final String PREVIOUS_PAGE_ENABLED_MESSAGE = "Previous page button should be enabled";
    public static final String PREVIOUS_PAGE_DISABLED_MESSAGE = "Previous page button should be disabled";
    public static final String PRODUCT_COUNT_MESSAGE = "Unexpected number of products on page ";
    public static final String REPEATED_PRODUCT_MESSAGE =
            "Product from the first page also appears on the second page: ";
    public static final String RESTORED_FIRST_PAGE_PRODUCTS_MESSAGE =
            "Returning to the first page should restore the original products in the same order";

    // Sorting
    public static final String SELECTED_SORT_MESSAGE = "Unexpected sort option on page ";
    public static final String PRICE_ORDER_MESSAGE = "Prices should be in ascending order on page ";
    public static final String PAGE_PRICE_BOUNDARY_MESSAGE =
            "The last price on page 1 should not exceed the first price on page 2";

    public static final String SORT_PRICE_ASC = "price,asc";
    public static final String SORT_PRICE_DESC = "price,desc";
    public static final String SORT_NAME_ASC = "name,asc";
    public static final String SORT_NAME_DESC = "name,desc";
    public static final String SEARCH_PRODUCT_QUERY = "Combination Pliers";
    public static final String SEARCH_WITHOUT_MATCHES_QUERY = "zzqnoresulttoolshop";
    public static final String NO_SEARCH_RESULTS_MESSAGE = "There are no products found.";
    public static final String DISTINCT_PRODUCT_NAMES_REQUIRED_MESSAGE = "Expected at least two distinct product names";
    public static final String PRODUCT_NAME_SORT_ORDER_MESSAGE = "Product names are not in the expected order for ";

    // Product filtering
    public static final String HAND_TOOLS_CATEGORY = "Hand Tools";
    public static final String PLIERS_CATEGORY = "Pliers";
    public static final String WRENCH_CATEGORY = "Wrench";
    public static final String FORGEFLEX_BRAND = "ForgeFlex Tools";
    public static final String MIGHTYCRAFT_BRAND = "MightyCraft Hardware";
    public static final List<String> FORGEFLEX_PLIERS = List.of(
            SEARCH_PRODUCT_QUERY.toLowerCase(Locale.ROOT), "pliers");
    public static final List<String> MIGHTYCRAFT_PLIERS = List.of(
            "bolt cutters", "long nose pliers", "slip joint pliers");
    public static final String FILTERED_PRODUCTS_MESSAGE = "Unexpected products after filtering by brand: ";
    public static final String RESTORED_PRODUCTS_MESSAGE = "Removing the brand should restore all category products";
    public static final String CATEGORY_SELECTED_MESSAGE = "The category should remain selected";
    public static final String BRAND_DESELECTED_MESSAGE = "The brand should be deselected";

    // Price range
    public static final int PRICE_SLIDER_PAGE_STEP = 20;
    public static final int EMPTY_RANGE_MIN = 141;
    public static final int EMPTY_RANGE_MAX = 160;
    public static final int EXPANDED_RANGE_MAX = 200;
    public static final List<Double> PRICES_61_TO_80 = List.of(61.16, 66.54, 73.59);
    public static final List<Double> PRICES_61_TO_81 = List.of(61.16, 66.54, 73.59, 80.19);
    public static final List<Double> PRICES_62_TO_81 = List.of(66.54, 73.59, 80.19);
    public static final List<Double> EXPANDED_RANGE_PRICES = List.of(172.52, 178.20);
    public static final String FILTERED_PRICES_MESSAGE = "Unexpected prices for the selected range";
    public static final String MINIMUM_PRICE_MESSAGE = "Unexpected lower price limit";
    public static final String MAXIMUM_PRICE_MESSAGE = "Unexpected upper price limit";
}
