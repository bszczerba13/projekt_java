package com.practicesoftwaretesting.pages.components;

import com.practicesoftwaretesting.pages.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static com.practicesoftwaretesting.utils.Constants.PRICE_SLIDER_PAGE_STEP;

/**
 * Component responsible for product filtering.
 */
public class FilterComponent extends BasePage {

    private final By filteringCompleted = By.cssSelector("[data-test='filter_completed']");

    @FindBy(css = "[role='slider'][aria-label='ngx-slider']")
    private WebElement minimumPriceSlider;

    @FindBy(css = "[role='slider'][aria-label='ngx-slider-max']")
    private WebElement maximumPriceSlider;

    public FilterComponent(WebDriver driver){
        super(driver);
    }

    public int getMinimumPrice(){
        return Integer.parseInt(waitForVisibility(minimumPriceSlider).getDomAttribute("aria-valuenow"));
    }

    public int getMaximumPrice(){
        return Integer.parseInt(waitForVisibility(maximumPriceSlider).getDomAttribute("aria-valuenow"));
    }

    @Step("Set price range from {minimum} to {maximum}")
    public void setPriceRange(int minimum, int maximum){
        // Move the upper handle first when the new range exceeds the current maximum.
        if (minimum >= getMaximumPrice()){
            setMaximumPrice(maximum);
            setSliderValue(minimumPriceSlider, minimum);
        } else {
            setSliderValue(minimumPriceSlider, minimum);
            setMaximumPrice(maximum);
        }
    }

    @Step("Set maximum price to {maximum}")
    public void setMaximumPrice(int maximum){
        setSliderValue(maximumPriceSlider, maximum);
    }

    private void setSliderValue(WebElement slider, int target){
        WebElement handle = waitForClickable(slider);
        int current = Integer.parseInt(handle.getDomAttribute("aria-valuenow"));
        int distance = Math.abs(target - current);
        Keys pageKey = Keys.PAGE_UP;
        Keys arrowKey = Keys.ARROW_RIGHT;
        if (target < current){
            pageKey = Keys.PAGE_DOWN;
            arrowKey = Keys.ARROW_LEFT;
        }
        for (int i = 0; i < distance / PRICE_SLIDER_PAGE_STEP; i++){
            handle.sendKeys(pageKey);
        }
        for (int i = 0; i < distance % PRICE_SLIDER_PAGE_STEP; i++){
            handle.sendKeys(arrowKey);
        }
        wait.until(ExpectedConditions.attributeToBe(handle, "aria-valuenow", String.valueOf(target)));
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
