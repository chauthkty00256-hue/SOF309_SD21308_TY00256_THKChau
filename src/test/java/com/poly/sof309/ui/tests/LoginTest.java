package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.listeners.ScreenshotTestListener;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4] KỊCH BẢN SELENIUM KIỂM THỬ ĐĂNG NHẬP (Page Object Model + TestNG)
 * - Mọi locator nằm trong LoginPage (không viết locator trong lớp test).
 * - Chạy Chrome Headless mặc định (CI GitHub Actions) hoặc -Dheadless=false để mở Chrome thật.
 * - Tự chụp ảnh lỗi vào screenshots/ qua ScreenshotTestListener khi test fail.
 * Truy vết: TC_AUTH_01 (Admin đăng nhập đúng), TC_AUTH_07 (sai mật khẩu).
 * =========================================================================
 */
@Listeners(ScreenshotTestListener.class)
public class LoginTest extends BaseUiTest {

    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverManager.initDriver();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test(groups = {"smoke", "auth"},
            description = "TC_AUTH_01: Admin đăng nhập đúng (admin / 123456) chuyển đến /admin/tong-quan")
    public void testLoginSuccessUI() {
        loginPage.open(baseUrl);
        loginPage.login("admin", "123456");

        Assert.assertTrue(loginPage.waitForRedirectTo("/admin/tong-quan"),
                "Sau khi đăng nhập thành công phải chuyển về /admin/tong-quan, URL hiện tại: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression", "auth"},
            description = "TC_AUTH_07: Sai mật khẩu hiển thị thông báo lỗi chung, không chuyển trang")
    public void testLoginWrongPasswordUI() {
        loginPage.open(baseUrl);
        loginPage.login("staff1", "SaiMatKhau@999");

        String toast = loginPage.waitForToastMessage();
        Assert.assertTrue(toast.contains("không chính xác"),
                "Thông báo lỗi phải chứa 'không chính xác', thực tế: " + toast);
        Assert.assertTrue(loginPage.isAuthViewVisible(), "Form đăng nhập phải vẫn hiển thị khi sai mật khẩu");
    }
}
