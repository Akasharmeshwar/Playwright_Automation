package com.demo.pages;

import com.demo.framework.DriverFactory;
import com.demo.framework.ReportManager;
import com.demo.framework.SmartLocator;
import com.microsoft.playwright.Page;

public class LoginPage {
    private static final String BASE_URL = "https://www.saucedemo.com";
    private final Page page;
    private final SmartLocator smartLocator;

    public LoginPage() {
        this.page = DriverFactory.getInstance().getPage();
        this.smartLocator = new SmartLocator(page);
    }

    public LoginPage navigateToLogin() {
        ReportManager.info("<b>Action:</b> Navigating to URL: " + BASE_URL);
        page.navigate(BASE_URL);
        return this;
    }

    public LoginPage enterUsername(String username) {
        ReportManager.info("<b>Action:</b> Typing username: <i>" + username + "</i>");
        smartLocator.findElement("#user-name").fill(username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        ReportManager.info("<b>Action:</b> Typing password");
        smartLocator.findElement("#password").fill(password);
        return this;
    }

    public DashboardPage clickLogin() {
        ReportManager.info("<b>Action:</b> Clicking on LOGIN button");
        smartLocator.findElement("#login-button").click();
        return new DashboardPage();
    }

    public DashboardPage login(String username, String password) {
        return navigateToLogin()
                .enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}
