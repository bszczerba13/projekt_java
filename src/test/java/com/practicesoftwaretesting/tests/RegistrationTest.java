package com.practicesoftwaretesting.tests;

import com.practicesoftwaretesting.base.BaseTest;
import com.practicesoftwaretesting.data.DataGenerator;
import com.practicesoftwaretesting.data.RegistrationData;
import com.practicesoftwaretesting.pages.AccountPage;
import com.practicesoftwaretesting.pages.LoginPage;
import com.practicesoftwaretesting.pages.RegistrationPage;
import io.qameta.allure.*;
import org.openqa.selenium.TimeoutException;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import static com.practicesoftwaretesting.utils.Constants.MISSING_EMAIL_MESSAGE;
import static com.practicesoftwaretesting.utils.Constants.USER_PAGE_TITLE;

@Epic("Authentication")
@Feature("Registration")
public class RegistrationTest extends BaseTest {
    private LoginPage loginPage;
    private RegistrationPage registrationPage;
    private RegistrationData data;

    @BeforeMethod
    public void setRegistrationPage(){
        loginPage = homePage.header.clickSignIn();
        registrationPage = loginPage.clickRegisterLink();
        data = new DataGenerator().registrationData();
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can register a new account and log in with it")
    public void registrationTest(){
        registrationPage.enterFirstName(data.firstName);
        registrationPage.enterLastName(data.lastName);
        registrationPage.enterDateOfBirth(data.dateOfBirth);
        registrationPage.selectCountry();
        registrationPage.enterPostalCode(data.postalCode);
        registrationPage.enterHouseNumber(data.houseNumber);
        registrationPage.enterPhone(data.phoneNumber);
        registrationPage.enterEmail(data.email);
        registrationPage.enterPassword(data.password);
        try {
            registrationPage.waitForAutofill();
        } catch (TimeoutException e) {
            // Autofill did not fill all fields, fill missing fields manually.
        }
        if (registrationPage.getStreetValue().isEmpty()){
            registrationPage.enterStreet(data.street);
        }
        if (registrationPage.getCityValue().isEmpty()){
            registrationPage.enterCity(data.city);
        }
        if (registrationPage.getStateValue().isEmpty()){
            registrationPage.enterState(data.state);
        }
        registrationPage.clickRegisterButton();
        Assert.assertTrue(loginPage.isPageTitleVisible());
        loginPage.enterEmail(data.email);
        loginPage.enterPassword(data.password);
        loginPage.clickLoginButton();
        AccountPage accountPage = new AccountPage(driver);
        Assert.assertEquals(accountPage.getPageTitle(), USER_PAGE_TITLE);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify validation message when email is missing")
    public void registrationTestMissingEmail(){
        registrationPage.enterFirstName(data.firstName);
        registrationPage.enterLastName(data.lastName);
        registrationPage.enterDateOfBirth(data.dateOfBirth);
        registrationPage.selectCountry();
        registrationPage.enterPostalCode(data.postalCode);
        registrationPage.enterHouseNumber(data.houseNumber);
        registrationPage.enterPhone(data.phoneNumber);
        registrationPage.enterPassword(data.password);
        try {
            registrationPage.waitForAutofill();
        } catch (TimeoutException e) {
            // Autofill did not fill all fields, fill missing fields manually.
        }
        if (registrationPage.getStreetValue().isEmpty()){
            registrationPage.enterStreet(data.street);
        }
        if (registrationPage.getCityValue().isEmpty()){
            registrationPage.enterCity(data.city);
        }
        if (registrationPage.getStateValue().isEmpty()){
            registrationPage.enterState(data.state);
        }
        registrationPage.clickRegisterButton();
        Assert.assertEquals(registrationPage.getMissingEmailMessage(), MISSING_EMAIL_MESSAGE);
    }
}
