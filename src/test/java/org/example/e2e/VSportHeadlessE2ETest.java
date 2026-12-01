package org.example.e2e;

import org.apache.catalina.startup.Tomcat;
import org.example.mock.LocalServerLauncher;
import org.example.ui.listeners.ScreenshotListener;
import org.example.ui.pages.CrudPage;
import org.example.ui.pages.LoginPage;
import org.example.ui.pages.RegisterPage;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Bộ kiểm thử UI E2E áp dụng Page Object Model (Tuần 3) & TestNG nâng cao (Tuần 4):
 * - Page Objects: LoginPage, RegisterPage, CrudPage (kế thừa BasePage dùng WebDriverWait).
 * - TestNG: groups = "smoke" / "regression", dependsOnMethods, @DataProvider, @Listeners(ScreenshotListener).
 * - Chạy Chrome Headless trên Ubuntu CI & hỗ trợ -Dheadless=false khi demo trực quan trên máy cục bộ.
 */
@Listeners(ScreenshotListener.class)
public class VSportHeadlessE2ETest {

    private static final Path SCREENSHOT_DIR = Paths.get("screenshots").toAbsolutePath();

    private Tomcat tomcat;
    private WebDriver driver;
    private String baseUrl;

    private LoginPage loginPage;
    private RegisterPage registerPage;
    private CrudPage crudPage;

    public WebDriver getDriver() {
        return driver;
    }

    @BeforeClass(alwaysRun = true)
    public void setUpSuite() throws Exception {
        System.setProperty("vsport.mock.mode", "true");
        Files.createDirectories(SCREENSHOT_DIR);

        String externalBaseUrl = System.getProperty("e2e.baseUrl", System.getenv("E2E_BASE_URL"));
        if (externalBaseUrl != null && !externalBaseUrl.isBlank()) {
            this.baseUrl = externalBaseUrl.replaceAll("/+$", "");
        } else {
            int port = Integer.parseInt(System.getProperty("e2e.port", "18080"));
            this.tomcat = LocalServerLauncher.start(port);
            this.baseUrl = "http://localhost:" + port;
            waitForServerReady(this.baseUrl + "/", 30_000);
        }

        configureChromeDriverIfPresent();

        ChromeOptions options = new ChromeOptions();
        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080",
                "--remote-allow-origins=*",
                "--disable-extensions",
                "--disable-infobars",
                "--disable-save-password-bubble"
        );
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        String chromeBinary = firstNonBlank(
                System.getProperty("chrome.binary"),
                System.getenv("CHROME_BIN")
        );
        if (chromeBinary != null && Files.exists(Paths.get(chromeBinary))) {
            options.setBinary(chromeBinary);
        }

        this.driver = new ChromeDriver(options);
        this.driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        this.driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        this.loginPage = new LoginPage(driver, baseUrl);
        this.registerPage = new RegisterPage(driver, baseUrl);
        this.crudPage = new CrudPage(driver, baseUrl);
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        return new Object[][]{
                {"khach1@vsport.vn", "sai_mat_khau_999", "wrong_pass"},
                {"khongtontai@vsport.vn", "123456", "unknown_email"}
        };
    }

    @DataProvider(name = "validCustomerAccounts")
    public Object[][] validCustomerAccounts() {
        return new Object[][]{
                {"khach2@vsport.vn", "123456", "khach2"},
                {"khach1@vsport.vn", "123456", "khach1"}
        };
    }

    @Test(priority = 1, groups = {"smoke"}, description = "Trang chủ V-SPORT tải thành công, không lỗi 500")
    public void test01_landingPageLoadsSuccessfully() throws Exception {
        loginPage.openHome();

        String title = loginPage.getTitle();
        String pageSource = loginPage.getPageSource();
        captureScreenshot("01_landing_page.png");

        Assert.assertNotNull(title, "Tiêu đề trang không được null");
        Assert.assertTrue(title.toUpperCase().contains("V-SPORT"),
                "Tiêu đề trang phải chứa 'V-SPORT', thực tế: " + title);
        Assert.assertFalse(pageSource.contains("HTTP Status 500"),
                "Trang chủ không được trả lỗi HTTP Status 500");
        Assert.assertFalse(pageSource.contains("ClassCastException"),
                "Trang chủ không được phát sinh ClassCastException");
    }

    @Test(priority = 2, groups = {"smoke"}, dataProvider = "invalidLoginData",
            description = "Đăng nhập sai mật khẩu/email hiển thị toast lỗi và không chuyển hướng")
    public void test02_loginInvalidCredentialsShowsErrorToast(String email, String password, String tag) throws Exception {
        loginPage.openLogin().login(email, password);

        String toastMsg = loginPage.waitForErrorToastMessage();
        captureScreenshot("02_login_invalid_" + tag + ".png");

        Assert.assertFalse(toastMsg.isBlank(),
                "Phải hiển thị nội dung thông báo lỗi trong #toastMessage khi đăng nhập thất bại");
        Assert.assertTrue(toastMsg.toLowerCase().contains("lỗi")
                        || toastMsg.toLowerCase().contains("không chính xác"),
                "Toast lỗi phải báo thông tin đăng nhập không chính xác, thực tế: " + toastMsg);
        Assert.assertTrue(loginPage.isStillOnLoginPage(),
                "Đăng nhập sai không được điều hướng vào khu vực đã đăng nhập, URL: " + loginPage.getCurrentUrl());
    }

    @Test(priority = 3, groups = {"smoke"}, dataProvider = "validCustomerAccounts",
            description = "Đăng nhập nhiều tài khoản khách hàng mẫu bằng @DataProvider thành công")
    public void test03_loginValidCustomerAccounts(String email, String password, String tag) throws Exception {
        loginPage.logout();
        loginPage.openLogin().login(email, password);
        loginPage.waitUntilRedirectedAwayFromLogin();

        String pageSource = loginPage.getPageSource();
        String bodyText = loginPage.getBodyText();
        captureScreenshot("03_customer_logged_in_" + tag + ".png");

        Assert.assertFalse(pageSource.contains("HTTP Status 500"),
                "Trang sau đăng nhập không được lỗi HTTP 500");
        Assert.assertFalse(pageSource.contains("ClassCastException"),
                "Đăng nhập không được phát sinh lỗi ClassCastException giữa classloader");
        Assert.assertFalse(bodyText.isBlank(),
                "Nội dung trang sau đăng nhập không được rỗng");
    }

    @Test(priority = 4, groups = {"regression"}, dependsOnMethods = {"test03_loginValidCustomerAccounts"},
            description = "Kiểm tra các trang khách hàng sau khi đăng nhập (đặt sân, tài khoản, giỏ hàng)")
    public void test04_customerPagesRenderMockData() throws Exception {
        loginPage.openPath("/customer/dat-san");
        String bookingSource = loginPage.getPageSource();
        captureScreenshot("04_customer_booking_facilities.png");
        Assert.assertFalse(bookingSource.contains("HTTP Status 500"), "Trang /customer/dat-san không được lỗi 500");
        Assert.assertFalse(bookingSource.contains("HTTP Status 404"), "Trang /customer/dat-san không được lỗi 404");
        Assert.assertFalse(bookingSource.contains("SQLException"), "Không được lộ SQLException trên giao diện");
        Assert.assertTrue(bookingSource.contains("V-SPORT") || bookingSource.contains("Quận 1"),
                "Trang đặt sân phải hiển thị dữ liệu cơ sở mẫu");

        loginPage.openPath("/customer/tai-khoan");
        String accountSource = loginPage.getPageSource();
        captureScreenshot("05_customer_account.png");
        Assert.assertFalse(accountSource.contains("HTTP Status 500"), "Trang /customer/tai-khoan không được lỗi 500");
        Assert.assertFalse(accountSource.contains("HTTP Status 404"), "Trang /customer/tai-khoan không được lỗi 404");

        loginPage.openPath("/customer/gio-hang");
        String cartSource = loginPage.getPageSource();
        captureScreenshot("06_customer_cart.png");
        Assert.assertFalse(cartSource.contains("HTTP Status 500"), "Trang /customer/gio-hang không được lỗi 500");
        Assert.assertFalse(cartSource.contains("HTTP Status 404"), "Trang /customer/gio-hang không được lỗi 404");
    }

    @Test(priority = 5, groups = {"regression"},
            description = "RegisterPage: kiểm thử validation form đăng ký với dữ liệu không hợp lệ")
    public void test05_registerPageClientValidation() throws Exception {
        loginPage.logout();
        registerPage.openRegisterTab()
                .fillForm("Nguyễn Test POM", "0901234567", "email-khong-hop-le", "123", "456", false)
                .submit();

        captureScreenshot("07_register_validation.png");

        Assert.assertTrue(registerPage.isEmailErrorVisible(),
                "Phải hiển thị lỗi #regEmailError cho email sai định dạng");
        Assert.assertTrue(registerPage.isPasswordErrorVisible(),
                "Phải hiển thị lỗi #regPasswordError cho mật khẩu yếu");
        Assert.assertTrue(registerPage.isConfirmPasswordErrorVisible(),
                "Phải hiển thị lỗi #regConfirmPasswordError khi xác nhận mật khẩu không khớp");
        Assert.assertTrue(registerPage.isTermsErrorVisible(),
                "Phải hiển thị lỗi #agreeTermsError khi chưa đồng ý điều khoản");
        Assert.assertTrue(registerPage.countVisibleValidationErrors() >= 4,
                "Phải phát hiện ít nhất 4 lỗi validation trên form đăng ký");
    }

    @Test(priority = 6, groups = {"regression"},
            description = "CrudPage (/manager/kho-dich-vu): kiểm thử trọn chu trình Create -> Read -> Update -> Delete")
    public void test06_managerProductCrudFullCycle() throws Exception {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis() % 100000);
        String sku = "E2E-" + uniqueSuffix;
        String initialName = "Nuoc Uong Selenium " + uniqueSuffix;
        String updatedName = "Nuoc Uong Updated " + uniqueSuffix;

        // 1. Đăng nhập tài khoản Quản lý cơ sở 1
        loginPage.logout();
        loginPage.openLogin().login("manager1@vsport.vn", "123456");
        loginPage.waitUntilRedirectedAwayFromLogin();

        // 2. CREATE sản phẩm mới tại /manager/kho-dich-vu
        crudPage.open()
                .createProduct(sku, initialName, "Chai", 8000, 15000, 25, "Sản phẩm tạo bởi Selenium POM E2E");

        // 3. READ (tìm kiếm theo SKU vừa tạo)
        crudPage.search(sku);
        captureScreenshot("08_crud_created.png");
        Assert.assertTrue(crudPage.containsProductText(initialName),
                "Sau khi Create và tìm kiếm, phải thấy sản phẩm: " + initialName);

        // 4. UPDATE tên và giá bán
        crudPage.editFirstProduct(updatedName, 18000);
        crudPage.search(sku);
        captureScreenshot("09_crud_updated.png");
        Assert.assertTrue(crudPage.containsProductText(updatedName),
                "Sau khi Update và tìm kiếm lại, phải thấy tên mới: " + updatedName);

        // 5. DELETE (xóa mềm qua hộp thoại xác nhận #customConfirmSubmitBtn)
        crudPage.deleteFirstProduct(updatedName);
        crudPage.search(sku);
        captureScreenshot("10_crud_deleted.png");
        Assert.assertFalse(crudPage.containsProductText(updatedName),
                "Sau khi Delete, sản phẩm không còn hiển thị ở danh sách đang hoạt động: " + updatedName);
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
        LocalServerLauncher.stop(tomcat);
    }

    private void captureScreenshot(String fileName) throws IOException {
        if (driver instanceof TakesScreenshot ts) {
            byte[] png = ts.getScreenshotAs(OutputType.BYTES);
            Files.write(SCREENSHOT_DIR.resolve(fileName), png);
        }
    }

    private static void waitForServerReady(String url, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        Throwable lastError = null;
        while (System.currentTimeMillis() < deadline) {
            try {
                HttpURLConnection conn = (HttpURLConnection) URI.create(url).toURL().openConnection();
                conn.setConnectTimeout(2000);
                conn.setReadTimeout(2000);
                conn.setRequestMethod("GET");
                int code = conn.getResponseCode();
                if (code >= 200 && code < 500) {
                    return;
                }
            } catch (Throwable t) {
                lastError = t;
            }
            Thread.sleep(300);
        }
        throw new IllegalStateException("Tomcat nhúng không sẵn sàng trong " + timeoutMs + "ms tại " + url, lastError);
    }

    private static void configureChromeDriverIfPresent() {
        String existing = firstNonBlank(
                System.getProperty("webdriver.chrome.driver"),
                System.getenv("CHROMEDRIVER_PATH")
        );
        if (existing != null && Files.exists(Paths.get(existing))) {
            System.setProperty("webdriver.chrome.driver", existing);
            return;
        }
        for (String linuxPath : new String[]{"/usr/bin/chromedriver", "/usr/local/bin/chromedriver"}) {
            if (Files.exists(Paths.get(linuxPath))) {
                System.setProperty("webdriver.chrome.driver", linuxPath);
                return;
            }
        }
        Path cacheRoot = Paths.get(System.getProperty("user.home"), ".cache", "selenium", "chromedriver");
        if (Files.isDirectory(cacheRoot)) {
            try (Stream<Path> walk = Files.walk(cacheRoot, 4)) {
                Optional<Path> driverBin = walk
                        .filter(Files::isRegularFile)
                        .filter(p -> {
                            String n = p.getFileName().toString().toLowerCase();
                            return n.equals("chromedriver") || n.equals("chromedriver.exe");
                        })
                        .max(Comparator.comparing(Path::toString));
                driverBin.ifPresent(path -> System.setProperty("webdriver.chrome.driver", path.toAbsolutePath().toString()));
            } catch (IOException ignored) {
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
