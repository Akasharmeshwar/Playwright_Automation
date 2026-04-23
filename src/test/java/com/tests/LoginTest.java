package com.tests;

import com.demo.framework.ReportManager;
import com.demo.framework.SmartLocator;
import com.demo.pages.DashboardPage;
import com.demo.pages.LoginPage;
import com.microsoft.playwright.Locator;
import org.junit.jupiter.api.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginTest extends BaseTest {

    private SmartLocator smart;

    @BeforeEach
    void setupSmartLocator() {
        smart = new SmartLocator(page);
    }

    private Locator addToCartBtn() { return smart.findElement("[data-test=\"add-to-cart-sauce-labs-backpack\"]"); }
    private Locator shoppingCart()  { return smart.findElement("[data-test=\"shopping-cart-link\"]"); }
    private Locator checkout()      { return smart.findElement("[data-test=\"checkout\"]"); }
    private Locator firstName()     { return smart.findElement("[data-test=\"firstName\"]"); }
    private Locator lastName()      { return smart.findElement("[data-test=\"lastName\"]"); }
    private Locator postalCode()    { return smart.findElement("[data-test=\"postalCode\"]"); }
    private Locator continueBtn()   { return smart.findElement("[data-test=\"continue\"]"); }
    private Locator finishBtn()     { return smart.findElement("[data-test=\"finish\"]"); }

    @Test
    @Order(1)
    @Tag("Regression")
    @DisplayName("TC01 - Successful Login")
    void testLogin() {
        ReportManager.getTest().assignAuthor("Akash");
        ReportManager.getTest().assignCategory("Regression");

        ReportManager.info("Starting Login process");
        DashboardPage dashboard = new LoginPage().login("standard_user", "secret_sauce");
        dashboard.verifyDashboardLoaded();

        ReportManager.pass("Login verified");
    }

    @Test
    @Order(2)
    @Tag("Smoke")
    @DisplayName("TC02 - Checkout Flow")
    void Checkout() {
        ReportManager.getTest().assignAuthor("Akash");
        ReportManager.getTest().assignCategory("Smoke");
        ReportManager.info("Starting checkout flow with Self-Healing active");
        new LoginPage().login("standard_user", "secret_sauce");
        addToCartBtn().click();
        shoppingCart().click();
        checkout().click();
        firstName().fill("Akash");
        lastName().fill("P");
        postalCode().fill("443244");
        continueBtn().click();
        finishBtn().click();
        ReportManager.pass("Checkout complete! If any locator had failed, SmartLocator would have healed it.");
    }
}
