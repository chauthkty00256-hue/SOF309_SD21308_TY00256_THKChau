# Dàn Ý Slide Thuyết Trình & Kịch Bản Demo — SOF309 (V-SPORT)

- **Đề tài:** Kiểm thử Tự động & CI/CD cho Hệ thống Quản lý & Đặt sân Thể thao **V-SPORT**
- **Mã dự án / Sinh viên:** `SOF309_SD21308_TY00256_THKChau`
- **Repository GitHub:** `https://github.com/chauthkty00256-hue/SOF309_SD21308_TY00256_THKChau`
- **Tổng số slide gợi ý:** 11 slide (thời lượng trình bày + demo: 7–10 phút)

---

## Slide 1 — Trang bìa
- **Tiêu đề:** KIỂM THỬ TỰ ĐỘNG & CI/CD DỰ ÁN WEB **V-SPORT**
- **Phụ đề:** Áp dụng JUnit 5, Mockito, Selenium WebDriver (POM), TestNG, GitHub Actions & AI-Assisted Testing (Y1 – Y6)
- **Thông tin:**
  - Môn học: Kiểm thử nâng cao (`SOF309`)
  - Lớp: `SD21308` — MSSV: `TY00256` — Sinh viên: `THKChau`
  - Link GitHub: `https://github.com/chauthkty00256-hue/SOF309_SD21308_TY00256_THKChau`
- **Hình minh họa gợi ý:** `screenshots/01_landing_page.png`

---

## Slide 2 — Tổng quan hệ thống V-SPORT & Kiến trúc Mock Mode (Y1)
- **Bài toán:** Hệ thống quản lý & đặt sân thể thao trực tuyến (Bóng đá, Cầu lông, Pickleball, Tennis...) hỗ trợ **4 vai trò**: Admin, Quản lý (Manager), Khách hàng (Customer), Lễ tân (Staff).
- **Công nghệ:** Java 17, Jakarta Servlet 6.0 (Tomcat 10.1), JSP/JSTL, Hibernate ORM 6.4 / JPA 3.1, BCrypt, PayOS/VietQR.
- **Điểm nổi bật cho kiểm thử (H2 + JSON Mock Mode):**
  - Tự động kích hoạt bằng `-Dvsport.mock.mode=true` (không phụ thuộc SQL Server / SMTP thật).
  - `SqlServerCompatDataSource` + `SqlServerSqlTranslator` chuyển đổi T-SQL sang H2 In-Memory.
  - `MockDataStore` nạp 8 tài khoản mẫu, 3 cơ sở, sản phẩm, lịch đặt sân từ `mock-data/vsport-mock-data.json`.
- **Tài liệu chuẩn hóa (Tuần 1):** `docs/SPECIFICATIONS.md` (44 KB), `docs/TEST_PLAN.md` (15 KB), `docs/TEST_CASES.md` (51 KB).

---

## Slide 3 — Cấu trúc thư mục quy chuẩn dự án
- Chèn cây thư mục gọn:
  - `pom.xml`, `testng.xml`, `.github/workflows/test.yml`
  - `docs/` (`CAI_DAT_VA_TRIEN_KHAI.md`, `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`, `ai-logs/01..06`)
  - `src/main/` (90 Controller/Servlet, 84 JSP, Mock Layer)
  - `src/test/` (73 file test gồm `org/example/...` và `com/poly/sof309/ui/...`)
  - `screenshots/` (ảnh bằng chứng các luồng UI & ảnh lỗi tự động)
- **Hình minh họa gợi ý:** Chụp màn hình cây thư mục trên GitHub hoặc VS Code.

---

## Slide 4 — Kiểm thử đơn vị (Unit & Controller Test với JUnit 5 + Mockito — Y3)
- **Phạm vi:** Kiểm thử tầng Controller (`DangNhapServletTest`, `DangNhapControllerTest`, `DangKyControllerTest`, `KhoDichVuManagerControllerTest`, `QuanLySanAndKhuyenMaiControllerTest`, `ApDungKhuyenMaiControllerTest`, `QuanLyNguoiDungAdminControllerTest`) và các Service nghiệp vụ cốt lõi (Tính giá sân, Hủy/Hoàn tiền, Tách hóa đơn, Đánh giá, Mã QR sân `SanQR`).
- **Kỹ thuật JUnit 5 áp dụng:**
  - **Mocking Servlet:** Dùng Mockito giả lập `HttpServletRequest`, `HttpServletResponse`, `HttpSession` (kiểm tra JSON trả về, `redirectUrl`, thuộc tính session, chống Open-Redirect).
  - **Data-Driven (`@ParameterizedTest` + `@CsvSource` / `@ValueSource`):** Kiểm thử 18+ bộ tài khoản (4 vai trò, SĐT `0/+84`, mật khẩu sai, trường rỗng, số sao ngoài biên `0, -1, 6, 100`).
  - **Exception & Timeout Testing (`assertThrows()`, `@Timeout`):** Kiểm tra ném đúng ngoại lệ (`ServletException`, `IllegalArgumentException`) khi tham số null/khung giờ sai và giới hạn thời gian `@Timeout(5s)`.
- **Kết quả thực tế (`mvn test`):** **370 tests run — 0 Failures — 0 Errors (`BUILD SUCCESS`)**.

---

## Slide 5 — Kiểm thử giao diện Selenium & Page Object Model (POM — Y3)
- **Kiến trúc POM (`ui/pages/`):** Tách biệt hoàn toàn locator DOM khỏi kịch bản kiểm thử:
  - `BasePage`: Đóng gói `WebDriver`, `WebDriverWait` (Explicit Wait 15s), `waitForPageReady()` (`document.readyState === "complete"`), `type()`, `click()`, `jsClick()`.
  - `LoginPage`: Trang chủ `/`, form đăng nhập `/?auth=login`, chờ toast lỗi `#successToast.active.error` và chờ chuyển hướng.
  - `RegisterPage`: Tab đăng ký, điền form và xác minh 4+ lỗi validation inline (`#regEmailError`, `#regPasswordError`, `#regConfirmPasswordError`, `#agreeTermsError`).
  - `CrudPage`: Tự động hóa trọn chu trình **Create → Read/Search → Update → Delete** sản phẩm tại `/manager/kho-dich-vu` (kèm hộp thoại xác nhận `#customConfirmSubmitBtn`).
- **Hình minh họa gợi ý:** Ghép 3 ảnh `screenshots/08_crud_created.png`, `09_crud_updated.png`, `10_crud_deleted.png`.

---

## Slide 6 — TestNG Nâng cao & Tự động chụp ảnh lỗi (Y4)
- **Điều phối bằng `testng.xml`:**
  - **`groups = "smoke"` / `"regression"`:** Tách nhóm test sống còn (Trang chủ, Đăng nhập) để có thể chạy nhanh bằng `mvn test -Pe2e-testng -Dgroups=smoke`.
  - **`@DataProvider`:** `invalidLoginData` (nhiều bộ sai mật khẩu/email + assert nội dung toast lỗi `#toastMessage`) và `validCustomerAccounts` (`khach2@vsport.vn`, `khach1@vsport.vn`).
  - **`dependsOnMethods`:** `test04_customerPagesRenderMockData` chỉ chạy khi `test03_loginValidCustomerAccounts` thành công.
  - **`ITestListener` (`ScreenshotListener`):** Đăng ký trong `testng.xml`, tự động chụp `screenshots/FAILED_<methodName>.png` trong `onTestFailure()`.
- **Kết quả thực tế (`mvn test -Pe2e-testng`):** **8/8 lượt chạy PASS — 0 Failures**, tạo 12 ảnh bằng chứng.
- **Hình minh họa gợi ý:** `screenshots/02_login_invalid_wrong_pass.png` và `screenshots/07_register_validation.png`.

---

## Slide 7 — Tự động hóa CI/CD trên GitHub Actions (Y5)
- **File cấu hình:** `.github/workflows/test.yml` chạy trên `ubuntu-latest` (tự động kích hoạt khi `push` / `pull_request` / `workflow_dispatch`).
- **Luồng thực thi 9 bước:**
  1. Checkout code & thiết lập **JDK 17 (Temurin)** kèm cache Maven.
  2. Cài đặt **Google Chrome Stable + ChromeDriver** tương thích Linux (`browser-actions/setup-chrome@v1`).
  3. Chạy **Pha 1 — Unit & Mock Integration Tests** (`mvn -B test -Dvsport.mock.mode=true`), sao lưu báo cáo JUnit 5.
  4. Chạy **Pha 2 — Selenium POM + TestNG Chrome Headless** (`--headless=new --no-sandbox --disable-dev-shm-usage --disable-gpu --window-size=1920,1080`).
  5. **Upload Artifacts (`actions/upload-artifact@v4`, `if: always()`):** Luôn đóng gói báo cáo Surefire/TestNG (`emailable-report.html`, `testng-results.xml`) và `screenshots/` lên tab Artifacts.
- **Hình minh họa gợi ý:**
  - Ảnh tab **Actions** (7/7 lần chạy xanh ✅, Run #7 mất `1m 20s`).
  - Ảnh mục **Artifacts** thấy gói `vsport-test-reports-and-screenshots`.

---

## Slide 8 — Nhật ký Phân tích Stack Trace & Debug bằng AI (Y6)
- Trình bày 4 lỗi thực tế điển hình đã phân tích & sửa triệt để (ghi chi tiết trong `docs/ai-logs/04_debug_logs_ai.md` và `06_code_review_ai.md`):
  1. **`ClassCastException` giữa 2 ClassLoader (`'app'` vs `ParallelWebappClassLoader`)** trên Tomcat nhúng khi Hibernate load `TaiKhoan` → Fix bằng `WebappLoader.setDelegate(true)` trong `LocalServerLauncher`.
  2. **`JdbcSQLSyntaxErrorException` lệch Schema H2 Mock** (thiếu `RequiresRefundReview`, sai `Status`→`TrangThai` trên `SanQRTokenHistory`, sai `ChiTietID`→`ChiTietKeoID` trên `ChiTietGhepKeo`, thiếu `UNIQUE` trên `SanQR`) → Đồng bộ `MockSchemaInitializer`.
  3. **Mockito `byte-buddy-agent` treo tiến trình trên JDK 21 & tương thích JDK 17** → Cấu hình `-XX:+IgnoreUnrecognizedVMOptions -XX:+EnableDynamicAgentLoading -javaagent:...` và tách 2 profile Maven (`unit-junit5`, `e2e-testng`).
  4. **Chrome 158 Password Manager làm rỗng `sendKeys()` sau lần đăng nhập đầu** → Tắt `password_manager_enabled` trong `ChromeOptions` + thêm `waitForPageReady()` & fallback JS trong `BasePage.type()`.

---

## Slide 9 — Quy trình ứng dụng AI có kiểm soát (`docs/ai-logs/`)
- Minh chứng đầy đủ **6/6 nhật ký AI** xuyên suốt 6 tuần (đúng chuẩn mẫu 4 mục điểm A):
  - `01_test_design_ai.md` — Dùng AI + RAG sinh `TEST_PLAN.md` & 91 `TEST_CASES.md` từ `SPECIFICATIONS.md`.
  - `02_junit_script_ai.md` — Thiết kế & sửa Unit Test Controller (`@CsvSource`, `assertThrows`, `@Timeout`, cô lập `SimpleRateLimiter`).
  - `03_selenium_pom_ai.md` — Xây dựng POM (`BasePage`, `LoginPage`, `RegisterPage`, `CrudPage`) & `ScreenshotListener`.
  - `04_debug_logs_ai.md` — Phân tích 6 stack trace lỗi thực tế (ClassLoader, H2 Schema, Mockito JDK 21, Surefire).
  - `05_github_actions_ai.md` — Cấu hình & tối ưu `.github/workflows/test.yml` (Ubuntu Chrome Headless + Upload Artifacts).
  - `06_code_review_ai.md` — Code review, tối ưu tính ổn định & dọn mã mẫu thừa trước bảo vệ.
- **Bài học rút ra:** Không dùng nguyên output của AI mà luôn kiểm chứng bằng thực thi thật (nhiều lỗi như `protected doPost`, `SimpleRateLimiter`, `setTimeout 1200ms` ở modal xóa chỉ lộ ra khi chạy test thật).

---

## Slide 10 — Kịch bản Demo trực tiếp (3 phút trước giảng viên)
1. **Demo Unit Test (30 giây):**
   ```powershell
   mvn test
   ```
   → Chỉ vào dòng `Tests run: 370, Failures: 0, Errors: 0` — `BUILD SUCCESS`.
2. **Demo Selenium POM + TestNG mở cửa sổ Chrome thật (1 phút 30 giây):**
   ```powershell
   mvn test -Pe2e-testng -Dheadless=false
   ```
   → Giảng viên nhìn trực tiếp Chrome tự mở trang chủ V-SPORT, thử đăng nhập sai (hiện toast đỏ), đăng nhập `khach2` & `khach1`, duyệt đặt sân/giỏ hàng, kiểm tra validation đăng ký, rồi đăng nhập `manager1` thực hiện **Thêm → Tìm → Sửa → Xóa** sản phẩm trên `/manager/kho-dich-vu`!
3. **Demo GitHub Actions & Artifacts (1 phút):**
   - Mở `https://github.com/chauthkty00256-hue/SOF309_SD21308_TY00256_THKChau/actions`
   - Mở Run **#7** (xanh ✅, `1m 20s`), mở gói Artifact `vsport-test-reports-and-screenshots` và mở file `emailable-report.html` + 1 ảnh chụp từ Ubuntu Headless.

---

## Slide 11 — Tổng kết & Hướng phát triển
- **Kết quả đạt được:** Hoàn thành 100% lộ trình 6 tuần (Y1–Y6):
  - **370** Unit/Controller/Integration tests PASS (`0 Failures, 0 Errors`).
  - **8/8** kịch bản Selenium POM + TestNG (có full CRUD) PASS.
  - **Đủ 6/6** file minh chứng AI (`docs/ai-logs/01..06`) & CI/CD GitHub Actions xanh ✅ kèm báo cáo Artifacts.
- **Hướng mở rộng:** Bổ sung JaCoCo đo độ phủ code (Code Coverage), mở rộng E2E cho luồng đặt sân + thanh toán QR giả lập, và chạy song song đa trình duyệt (Chrome + Firefox) bằng `parallel="tests"` trong TestNG.

---

## Phụ lục: Câu hỏi giảng viên hay hỏi & Cách trả lời nhanh

1. **"Tại sao trên GitHub Actions không có SQL Server mà test vẫn chạy được?"**
   - *Trả lời:* Dự án tích hợp lớp Mock Mode (`VSPORT_MOCK_MODE=true`) dùng **H2 In-Memory ở chế độ `MODE=MSSQLServer`** kết hợp `SqlServerSqlTranslator` (dịch T-SQL) và dữ liệu mẫu `mock-data/vsport-mock-data.json`, kèm Tomcat 10.1 nhúng (`LocalServerLauncher`) nên chạy hoàn toàn độc lập trên Ubuntu CI.
2. **"Làm sao tách Unit Test (JUnit 5) và UI Test (TestNG) không chạy chồng chéo?"**
   - *Trả lời:* Trong `pom.xml` tách thành 2 Maven profile độc lập: `unit-junit5` (`activeByDefault=true`, dùng `surefire-junit-platform`) và `e2e-testng` (dùng `surefire-testng` đọc `testng.xml`).
3. **"Tại sao khi chạy Selenium trên Ubuntu CI cần `--no-sandbox` và `--disable-dev-shm-usage`?"**
   - *Trả lời:* Runner Ubuntu trên GitHub chạy trong môi trường container không có màn hình (display) và dung lượng `/dev/shm` nhỏ; hai cờ này cùng `--headless=new` giúp Chrome khởi chạy ổn định mà không bị crash bộ nhớ chia sẻ hay lỗi quyền sandbox Linux.
4. **"Ảnh lỗi được chụp lúc nào?"**
   - *Trả lời:* `ScreenshotListener` cài đặt `ITestListener` (đăng ký trong `testng.xml`), khi có bất kỳ test nào fail thì `onTestFailure()` tự lấy `WebDriver` từ `ITestResult.getInstance()` chụp `screenshots/FAILED_<methodName>.png`, sau đó bước `actions/upload-artifact@v4` có `if: always()` vẫn đẩy ảnh đó lên GitHub Artifacts để lập trình viên xem lại.
