package com.demo.framework;

import com.aventstack.extentreports.Status;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmartLocator {
    private final Page page;

    public SmartLocator(Page page) {
        this.page = page;
    }

    public Locator findElement(String selector) {
        try {
            Locator locator = page.locator(selector);
            locator.first().waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(3000));
            return locator.first();
        } catch (Exception e) {
            ReportManager.log(Status.WARNING, "Locator '" + selector + "' not found. Attempting Auto-Healing...");
            return heal(selector);
        }
    }

    private Locator heal(String selector) {
        String keyword = extractKeyword(selector);
        String[] strategies = {
                "text='" + keyword + "'",
                "internal:text=\"" + keyword + "\"i",
                "id=" + keyword,
                "[name='" + keyword + "']",
                "[placeholder*='" + keyword + "']"
        };

        for (String strategy : strategies) {
            try {
                Locator backup = page.locator(strategy);
                backup.first().waitFor(new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(2000));
                ReportManager.log(Status.INFO, "Auto-Healed: Element found using strategy: " + strategy);
                return backup.first();
            } catch (Exception ignored) {
            }
        }
        ReportManager.log(Status.FAIL, "All healing strategies failed for selector: " + selector);
        throw new RuntimeException("CRITICAL: All healing strategies failed for: " + selector);
    }

    private String extractKeyword(String selector) {
        Pattern pattern = Pattern.compile("['\"]([^'\"]+)['\"]");
        Matcher matcher = pattern.matcher(selector);
        return matcher.find() ? matcher.group(1) : selector.replaceAll("[^a-zA-Z0-9]", "");
    }
}
