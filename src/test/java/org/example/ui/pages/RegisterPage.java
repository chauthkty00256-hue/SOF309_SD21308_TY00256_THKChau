package org.example.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object cho tab Đăng ký tài khoản trên trang Auth V-SPORT (/?auth=login -> registerCol).
 */
public class RegisterPage extends BasePage {

    private static final By REGISTER_TAB_BTN = By.cssSelector("button.auth-tab-btn[data-target='registerCol']");
    private static final By REG_NAME = By.id("regName");
    private static final By REG_PHONE = By.id("regPhone");
    private static final By REG_EMAIL = By.id("regEmail");
    private static final By REG_PASSWORD = By.id("regPassword");
    private static final By REG_CONFIRM_PASSWORD = By.id("regConfirmPassword");
    private static final By AGREE_TERMS = By.id("agreeTerms");
    private static final By SUBMIT_BTN = By.id("registerSubmitBtn");

    private static final By NAME_ERROR = By.id("regNameError");
    private static final By PHONE_ERROR = By.id("regPhoneError");
    private static final By EMAIL_ERROR = By.id("regEmailError");
    private static final By PASSWORD_ERROR = By.id("regPasswordError");
    private static final By CONFIRM_ERROR = By.id("regConfirmPasswordError");
    private static final By TERMS_ERROR = By.id("agreeTermsError");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage openRegisterTab() {
        openPath("/?auth=login");
        // Trên desktop hiển thị song song 2 cột, trên màn nhỏ cần bấm tab Đăng ký
        List<WebElement> tabs = driver.findElements(REGISTER_TAB_BTN);
        if (!tabs.isEmpty() && tabs.get(0).isDisplayed()) {
            tabs.get(0).click();
        }
        waitVisible(REG_NAME);
        return this;
    }

    public RegisterPage fillForm(String fullName, String phone, String email,
                                 String password, String confirmPassword, boolean agreeTerms) {
        type(REG_NAME, fullName);
        type(REG_PHONE, phone);
        type(REG_EMAIL, email);
        type(REG_PASSWORD, password);
        type(REG_CONFIRM_PASSWORD, confirmPassword);

        WebElement checkbox = waitPresent(AGREE_TERMS);
        if (checkbox.isSelected() != agreeTerms) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
        }
        return this;
    }

    public RegisterPage submit() {
        jsClick(SUBMIT_BTN);
        return this;
    }

    public boolean isEmailErrorVisible() {
        return isErrorVisible(EMAIL_ERROR);
    }

    public boolean isPasswordErrorVisible() {
        return isErrorVisible(PASSWORD_ERROR);
    }

    public boolean isConfirmPasswordErrorVisible() {
        return isErrorVisible(CONFIRM_ERROR);
    }

    public boolean isTermsErrorVisible() {
        return isErrorVisible(TERMS_ERROR);
    }

    public int countVisibleValidationErrors() {
        By[] allErrors = {NAME_ERROR, PHONE_ERROR, EMAIL_ERROR, PASSWORD_ERROR, CONFIRM_ERROR, TERMS_ERROR};
        int count = 0;
        for (By err : allErrors) {
            if (isErrorVisible(err)) {
                count++;
            }
        }
        return count;
    }

    private boolean isErrorVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        if (elements.isEmpty()) {
            return false;
        }
        WebElement el = elements.get(0);
        String cls = el.getAttribute("class");
        return el.isDisplayed() || (cls != null && cls.contains("show"));
    }
}
