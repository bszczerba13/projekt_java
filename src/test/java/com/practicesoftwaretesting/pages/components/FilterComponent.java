package com.practicesoftwaretesting.pages.components;

import com.practicesoftwaretesting.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Component responsible for product filtering.
 */
public class FilterComponent extends BasePage {

    private final By filteringCompleted = By.cssSelector("[data-test='filter_completed']");

    public FilterComponent(WebDriver driver){
        super(driver);
    }

    /**
     * Selects category filter dynamically using category name.
     *
     * @param category category name
     */
    @Step("Filter products by category: {category}")
    public void filterByCategory(String category){
        WebElement locator = driver.findElement(By.xpath("//label[contains(text(), '" + category + "')]"));
        click(locator);
        waitForPresence(filteringCompleted);
    }

    private WebElement getBrandCheckbox(String brand){
        By locator = By.xpath("//label[normalize-space(.)='" + brand + "']//input[@name='brand_id']");
        return driver.findElement(locator);
    }

    @Step("Select brand: {brand}")
    public void selectBrand(String brand){
        WebElement checkbox = getBrandCheckbox(brand);
        if (!checkbox.isSelected()){
            click(checkbox);
        }
    }

    @Step("Deselect brand: {brand}")
    public void deselectBrand(String brand){
        WebElement checkbox = getBrandCheckbox(brand);
        if (checkbox.isSelected()){
            click(checkbox);
        }
    }

    public boolean isBrandSelected(String brand){
        return getBrandCheckbox(brand).isSelected();
    }

    public boolean isCategorySelected(String category){
        By locator = By.xpath("//label[normalize-space(.)='" + category + "']//input[@name='category_id']");
        return driver.findElement(locator).isSelected();
    }
}
