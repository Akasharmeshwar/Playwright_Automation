package com.demo.pages;

import com.demo.framework.DriverFactory;
import com.demo.framework.ReportManager;
import com.demo.framework.SmartLocator;
import com.microsoft.playwright.Page;

public class DashboardPage {
    private final Page page;
    private final SmartLocator smartLocator;

    public DashboardPage() {
        this.page = DriverFactory.getInstance().getPage();
        this.smartLocator = new SmartLocator(page);
    }

    public DashboardPage verifyDashboardLoaded() {
        ReportManager.info("<b>Action:</b> Verifying Dashboard inventory list is visible");
        if (smartLocator.findElement(".inventory_list").isVisible()) {
            ReportManager.pass("Inventory list is visible");
        } else {
            throw new RuntimeException("Dashboard not loaded");
        }
        return this;
    }

    public void performVisualRegression() {}
}
