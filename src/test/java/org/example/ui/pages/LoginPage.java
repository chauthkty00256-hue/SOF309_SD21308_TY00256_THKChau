package org.example.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object cho màn hình Trang chủ & Đăng nhập V-SPORT (/?auth=login).
 */
public class LoginPage extends BasePage {

    private static final By LOGIN_TAB_BTN = By.cssSelector("button.auth-tab-btn[data-target='loginCol']");
    private static final By EMAIL_INPUT = By.id("loginEmail");
    private static final By PASSWORD_INPUT = By.id("loginPassword");
    private static final By SUBMIT_BTN = By.id("loginSubmitBtn");
    private static final By TOAST_BOX = By.id("successToast");
    private static final By TOAST_MESSAGE = By.id("toastMessage");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage openHome() {
        openPath("/");
        return this;
    }

    public LoginPage openLogin() {
        openPath("/?auth=login");
        waitVisible(EMAIL_INPUT);
        return this;
    }

    public LoginPage ensureLoginTabActive() {
        if (!driver.findElements(LOGIN_TAB_BTN).isEmpty()) {
            WebElement tab = driver.findElement(LOGIN_TAB_BTN);
            if (!tab.getAttribute("class").contains("active")) {
                tab.click();
            }
        }
        waitVisible(EMAIL_INPUT);
        return this;
    }

    public LoginPage login(String identifier, String password) {
        type(EMAIL_INPUT, identifier);
        type(PASSWORD_INPUT, password);
        String emailVal = driver.findElement(EMAIL_INPUT).getAttribute("value");
        String passVal = driver.findElement(PASSWORD_INPUT).getAttribute("value");
        System.out.println("[LoginPage] Submitting url=" + getCurrentUrl()
                + " emailVal='" + emailVal + "' passLen=" + (passVal == null ? 0 : passVal.length()));
        jsClick(SUBMIT_BTN);
        return this;
    }

    public String waitForErrorToastMessage() {
        wait.until(d -> {
            WebElement toast = d.findElement(TOAST_BOX);
            String cls = toast.getAttribute("class");
            return cls != null && cls.contains("active") && cls.contains("error");
        });
        waitClickable(SUBMIT_BTN);
        return driver.findElement(TOAST_MESSAGE).getText().trim();
    }

    public void waitUntilRedirectedAwayFromLogin() {
        wait.until(d -> {
            String url = d.getCurrentUrl();
            return url != null && !url.contains("auth=login");
        });
        waitPresent(By.tagName("body"));
    }

    public boolean isStillOnLoginPage() {
        String url = getCurrentUrl();
        return url != null && (url.contains("auth=login") || url.endsWith("/"));
    }

    public void logout() {
        openPath("/logout");
    }
}
