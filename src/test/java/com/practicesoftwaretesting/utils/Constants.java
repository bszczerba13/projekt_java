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
    public static final String NO_NON_ECO_PRODUCT_MESSAGE = "No available product without an eco badge found on the current catalog page";

    // User roles
    public static final String ADMIN_ROLE = "admin";
    public static final String USER_ROLE = "user";

    // Account page titles
    public static final String ADMIN_PAGE_TITLE = "Sales over the years";
    public static final String USER_PAGE_TITLE = "My account";

    // Payment methods
    public static final String CREDIT_CARD = "credit-card";

    // Sorting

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
}
