package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.listeners.ScreenshotTestListener;
import org.apache.catalina.startup.Tomcat;
import org.example.mock.LocalServerLauncher;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.time.Duration;

/**
 * [Y4 - P2] Lớp nền dùng chung cho toàn bộ kịch bản Selenium + TestNG trong testng.xml.
 * - Khởi động DUY NHẤT 1 máy chủ Embedded Tomcat 10.1 ở chế độ H2 + JSON Mock Mode cho cả Suite
 *   (tránh việc tắt Tomcat thứ nhất làm đóng pool HikariCP dùng chung của JVM).
 * - Hỗ trợ truyền -De2e.baseUrl=... hoặc -Dui.baseUrl=... để chạy trên máy chủ có sẵn.
 * - Chờ máy chủ sẵn sàng bằng FluentWait (không dùng Thread.sleep).
 */
public abstract class BaseUiTest {

    protected static String baseUrl;
    private static Tomcat embeddedTomcat;

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() throws Exception {
        ensureServerStarted();
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        stopSharedServer();
    }

    public static synchronized String ensureServerStarted() throws Exception {
        Files.createDirectories(ScreenshotTestListener.SCREENSHOT_DIR);
        if (baseUrl != null) {
            return baseUrl;
        }

        String external = firstNonBlank(
                System.getProperty("e2e.baseUrl"),
                System.getenv("E2E_BASE_URL"),
                System.getProperty("ui.baseUrl"),
                System.getenv("UI_BASE_URL")
        );
        if (external != null && !external.startsWith("${")) {
            baseUrl = external.replaceAll("/+$", "");
            return baseUrl;
        }

        int port = Integer.parseInt(firstNonBlank(
                System.getProperty("e2e.port"),
                System.getProperty("ui.port"),
                "18080"
        ));
        java.nio.file.Path sourceJson = java.nio.file.Paths.get("mock-data", "vsport-mock-data.json").toAbsolutePath();
        java.nio.file.Path tempDir = java.nio.file.Paths.get("target", "test-mock-data").toAbsolutePath();
        Files.createDirectories(tempDir);
        java.nio.file.Path isolatedJson = tempDir.resolve("vsport-ui-mock-data.json");
        if (Files.exists(sourceJson)) {
            Files.copy(sourceJson, isolatedJson, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.setProperty("vsport.mock.file", isolatedJson.toString());
        }
        embeddedTomcat = LocalServerLauncher.start(port);
        baseUrl = "http://localhost:" + port;
        waitForServerReady(baseUrl + "/", Duration.ofSeconds(30));
        return baseUrl;
    }

    public static synchronized void stopSharedServer() {
        if (embeddedTomcat != null) {
            LocalServerLauncher.stop(embeddedTomcat);
            embeddedTomcat = null;
        }
        baseUrl = null;
    }

    private static void waitForServerReady(String url, Duration timeout) {
        new FluentWait<>(url)
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(Exception.class)
                .withMessage("Tomcat nhúng không sẵn sàng tại " + url)
                .until(BaseUiTest::isServerReachable);
    }

    private static boolean isServerReachable(String targetUrl) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(targetUrl).toURL().openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(2000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            conn.disconnect();
            return code >= 200 && code < 500;
        } catch (Exception e) {
            return false;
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
