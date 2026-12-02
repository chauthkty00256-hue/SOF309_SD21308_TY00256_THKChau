package com.poly.sof309.ui.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * [Y4 - P2] Quản lý WebDriver tập trung theo ThreadLocal giúp:
 * - Mỗi luồng test độc lập trình duyệt.
 * - ScreenshotTestListener (ITestListener) luôn truy xuất đúng WebDriver đang lỗi để chụp ảnh.
 * - Mặc định chạy Chrome Headless (giống CI GitHub Actions); truyền -Dheadless=false để mở Chrome thật khi demo.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver initDriver() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1440,900",
                "--remote-allow-origins=*",
                "--disable-save-password-bubble"
        );
        // Tắt trình quản lý mật khẩu của Chrome để không chiếm focus làm rỗng sendKeys() ở lần đăng nhập sau
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        String chromeBinary = firstNonBlank(System.getProperty("chrome.binary"), System.getenv("CHROME_BIN"));
        if (chromeBinary != null && Files.exists(Paths.get(chromeBinary))) {
            options.setBinary(chromeBinary);
        }

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        DRIVER_THREAD_LOCAL.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    public static void setDriver(WebDriver driver) {
        DRIVER_THREAD_LOCAL.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER_THREAD_LOCAL.remove();
            }
        }
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return null;
    }
}
