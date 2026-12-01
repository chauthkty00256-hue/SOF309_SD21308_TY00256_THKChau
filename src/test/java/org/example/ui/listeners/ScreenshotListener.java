package org.example.ui.listeners;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * TestNG ITestListener (Tuần 4 - Y4):
 * Tự động ghi log vòng đời ca kiểm thử và chụp ảnh màn hình vào thư mục screenshots/
 * ngay khi bất kỳ ca kiểm thử UI nào thất bại (onTestFailure).
 */
public class ScreenshotListener implements ITestListener {

    private static final Path SCREENSHOT_DIR = Paths.get("screenshots").toAbsolutePath();

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("[TestNG Listener] START  : " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[TestNG Listener] PASS   : " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[TestNG Listener] SKIPPED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        System.err.println("[TestNG Listener] FAILED : " + testName);

        WebDriver driver = extractDriver(result.getInstance());
        if (driver instanceof TakesScreenshot ts) {
            try {
                Files.createDirectories(SCREENSHOT_DIR);
                String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
                Path outFile = SCREENSHOT_DIR.resolve("FAILED_" + safeName + ".png");
                Files.write(outFile, ts.getScreenshotAs(OutputType.BYTES));
                System.err.println("[TestNG Listener] Đã lưu ảnh lỗi tại: " + outFile);
            } catch (Exception e) {
                System.err.println("[TestNG Listener] Không thể chụp ảnh lỗi: " + e.getMessage());
            }
        }
    }

    private WebDriver extractDriver(Object testInstance) {
        if (testInstance == null) {
            return null;
        }
        try {
            Method getter = testInstance.getClass().getMethod("getDriver");
            Object val = getter.invoke(testInstance);
            if (val instanceof WebDriver wd) {
                return wd;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
