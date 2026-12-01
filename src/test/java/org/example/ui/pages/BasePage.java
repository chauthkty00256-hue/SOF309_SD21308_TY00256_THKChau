package org.example.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Lớp cơ sở cho mô hình Page Object Model (POM - Tuần 3).
 * Đóng gói WebDriver, WebDriverWait và các thao tác tương tác DOM an toàn.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final String baseUrl;

    protected BasePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void openPath(String path) {
        String normalized = path.startsWith("/") ? path : "/" + path;
        driver.get(baseUrl + normalized);
        waitForPageReady();
    }

    protected void waitForPageReady() {
        waitPresent(By.tagName("body"));
        wait.until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        el.clear();
        el.sendKeys(text);
        String actual = el.getAttribute("value");
        if (actual == null || !actual.equals(text)) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    el, text
            );
        }
    }

    protected void click(By locator) {
        WebElement el = waitClickable(locator);
        el.click();
    }

    protected void jsClick(By locator) {
        WebElement el = waitPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageSource() {
        return driver.getPageSource();
    }

    public String getBodyText() {
        return waitPresent(By.tagName("body")).getText();
    }
}
