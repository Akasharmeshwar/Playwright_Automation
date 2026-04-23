package com.demo.framework;

import com.microsoft.playwright.*;
import java.util.Arrays;

public class DriverFactory {
    private static volatile DriverFactory instance;
    private final ThreadLocal<Browser> browserThreadLocal = new ThreadLocal<>();
    private final ThreadLocal<BrowserContext> contextThreadLocal = new ThreadLocal<>();
    private final ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
    private Playwright playwright;

    private DriverFactory() {
        playwright = Playwright.create();
    }

    public static DriverFactory getInstance() {
        if (instance == null) {
            synchronized (DriverFactory.class) {
                if (instance == null) {
                    instance = new DriverFactory();
                }
            }
        }
        return instance;
    }

    public void initializeBrowser(String browserType) {
        // Changed default to false so browser opens by default
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        BrowserType browserTypeObj;
        switch (browserType.toLowerCase()) {
            case "firefox":
                browserTypeObj = playwright.firefox();
                break;
            case "webkit":
                browserTypeObj = playwright.webkit();
                break;
            case "chromium":
            default:
                browserTypeObj = playwright.chromium();
        }

        Browser browser = browserTypeObj.launch(new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setArgs(Arrays.asList("--no-sandbox", "--disable-setuid-sandbox", "--disable-dev-shm-usage")));
        browserThreadLocal.set(browser);
    }

    public void initializeContext(BrowserContext context) {
        contextThreadLocal.set(context);
    }

    public void initializePage(Page page) {
        pageThreadLocal.set(page);
    }

    public Browser getBrowser() {
        return browserThreadLocal.get();
    }

    public BrowserContext getContext() {
        return contextThreadLocal.get();
    }

    public Page getPage() {
        return pageThreadLocal.get();
    }

    public void closeBrowser() {
        Browser browser = browserThreadLocal.get();
        if (browser != null) {
            browser.close();
            browserThreadLocal.remove();
        }
    }

    public void closeContext() {
        BrowserContext context = contextThreadLocal.get();
        if (context != null) {
            context.close();
            contextThreadLocal.remove();
        }
    }

    public void closePage() {
        Page page = pageThreadLocal.get();
        if (page != null) {
            page.close();
            pageThreadLocal.remove();
        }
    }

    public void quit() {
        closePage();
        closeContext();
        closeBrowser();
        if (playwright != null) {
            playwright.close();
        }
    }
}
