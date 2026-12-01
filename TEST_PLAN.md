# TEST PLAN — Kế hoạch Kiểm thử Dự án V-SPORT

- **Mã học phần / Nhóm:** `SOF309_SD21308_TY00256_THKChau`
- **Hệ thống kiểm thử (SUT):** Ứng dụng Web V-SPORT (`org.example:Backend_java`)
- **Phiên bản tài liệu:** 1.0 (cập nhật 2026-12-01)

---

## 1. Mục tiêu kiểm thử

1. Đảm bảo tính chính xác của các quy tắc nghiệp vụ cốt lõi (xác thực, phân quyền, đặt sân, tính giá, hủy/hoàn tiền, tách hóa đơn, đánh giá, mã QR sân, điểm uy tín).
2. Xác minh tầng Controller/Servlet xử lý đúng tham số đầu vào, định dạng phản hồi (AJAX JSON / redirect), phiên làm việc (`HttpSession`) và tình huống ngoại lệ.
3. Kiểm thử tự động giao diện người dùng (UI E2E) theo mẫu thiết kế **Page Object Model (POM)** kết hợp **Selenium 4 + TestNG 7** cho các luồng quan trọng (Trang chủ, Đăng nhập, Đăng ký, Đặt sân/Khách hàng, CRUD Kho dịch vụ của Quản lý).
4. Tự động hóa toàn bộ quá trình kiểm thử trên **GitHub Actions (`ubuntu-latest`)** với **Chrome Headless**, xuất báo cáo Surefire/TestNG và ảnh chụp màn hình lên Artifacts kể cả khi có lỗi.

---

## 2. Phạm vi kiểm thử

### Trong phạm vi (In-Scope)
- **Unit Test & Service Logic (JUnit 5 + Mockito):**
  - Controller: `DangNhapServlet` (`src/test/java/org/example/controllers/DangNhapServletTest.java`).
  - Service nghiệp vụ: `DanhGiaService`, `KhuyenMaiService`, `NotificationService`, `RefundService`, `PayOSConfigChallenge`, `PayOSConfigurationService`, `ServiceBillSeparationService`, `BookingCancellationService`, `CourtPricingService`, `CheckInWindow`, `NoShowEligibility`, `CustomerReputation`, `PasswordResetChallenge`, `SanQRService`, `SanQRManagerFeature`.
  - Utility: `AuthPortalPolicy`, `PageResult`, `PaginationRequest`, `PaginationUtils`, `PhoneUtil`, `SecretMaskUtil`, `TimeUtil`, `VietQrUrl`.
  - Mock Infrastructure Integration: `MockModeSmokeTest` (H2 + JSON CRUD đầy đủ).
- **UI Automated E2E Testing (Selenium WebDriver + TestNG + POM):**
  - Page Objects: `BasePage`, `LoginPage`, `RegisterPage`, `CrudPage`.
  - TestNG nâng cao: `groups = "smoke"` / `"regression"`, `dependsOnMethods`, `@DataProvider`, `ITestListener` (`ScreenshotListener`).
  - Luồng UI: Tải trang chủ, đăng nhập sai/đúng (nhiều tài khoản), validation đăng ký, đặt sân/tài khoản/giỏ hàng khách hàng, và đầy đủ **Create → Read/Search → Update → Delete** sản phẩm tại `/manager/kho-dich-vu`.
- **CI/CD Pipeline:** `.github/workflows/test.yml` trên `ubuntu-latest`.

### Ngoài phạm vi (Out-of-Scope)
- Kiểm thử tải/hiệu năng quy mô lớn (JMeter/k6).
- Tích hợp cổng thanh toán PayOS thật, Cloudinary cloud upload thật và gửi email SMTP thật (được cô lập bởi Mock Mode H2 + JSON).
- Các script tiện ích migration SQL Server thủ công (`org.example.*Test` ở root package — đã tách loại trừ khỏi pha CI).

---

## 3. Chiến lược & Mức độ kiểm thử

| Mức độ | Công cụ / Framework | Lệnh thực thi | Môi trường dữ liệu |
|---|---|---|---|
| **Unit & Controller Test** | JUnit 5 (`5.10.2`), Mockito (`5.11.0`) | `mvn test` (profile mặc định `unit-junit5`) | Mock Object + H2 In-Memory (`vsport.mock.mode=true`) |
| **Mock Integration / Smoke** | JUnit 5 + H2 (`2.2.224`) + Hibernate 6 | `mvn test` (`MockModeSmokeTest`, `SanQR*Test`) | H2 In-Memory + `mock-data/vsport-mock-data.json` |
| **UI E2E (Smoke & Regression)** | Selenium (`4.20.0`), TestNG (`7.10.2`), Chrome Headless | `mvn test -Pe2e-testng` (hoặc `-Dgroups=smoke`) | Embedded Tomcat 10.1 (`localhost:18080`) + H2 Mock |
| **CI/CD Tự động** | GitHub Actions (`ubuntu-latest`), JDK 17 Temurin, `setup-chrome@v1` | Tự động khi `push` / `pull_request` / `workflow_dispatch` | `VSPORT_MOCK_MODE=true`, Chrome Headless Linux |

---

## 4. Kỹ thuật thiết kế ca kiểm thử áp dụng

1. **Phân vùng tương đương & Giá trị biên (EP / BVA):** kiểm thử số sao đánh giá (`0, -1, 6, 100` vs `1..5`), phân trang, khung giờ lên đèn, tỷ lệ giảm giá, kiểm tra định dạng SĐT/Email.
2. **Kiểm thử tham số hóa (Data-Driven Testing):**
   - JUnit 5 `@ParameterizedTest` + `@CsvSource` và `@ValueSource` (`DangNhapServletTest`, `DanhGiaServiceTest`).
   - TestNG `@DataProvider` cho các bộ tài khoản đăng nhập hợp lệ / không hợp lệ (`VSportHeadlessE2ETest`).
3. **Kiểm thử ngoại lệ (Exception Testing):** `assertThrows()` trên các tham số rỗng/null, trạng thái không hợp lệ và lỗi nghiệp vụ.
4. **Kiểm thử luồng phụ thuộc & nhóm chức năng (TestNG Groups & Dependencies):**
   - `groups = "smoke"` bảo vệ các tính năng sống còn (Trang chủ, Đăng nhập).
   - `dependsOnMethods` đảm bảo các test trang sau đăng nhập / CRUD chỉ chạy khi bước đăng nhập tương ứng đã thành công.

---

## 5. Môi trường & Công cụ kiểm thử

- **Ngôn ngữ & Build:** JDK 17 (CI) / JDK 21 (Local), Apache Maven 3.9+, `maven-surefire-plugin 3.2.5`.
- **Trình duyệt & WebDriver:** Google Chrome Stable + ChromeDriver (chế độ `--headless=new --no-sandbox --disable-dev-shm-usage --disable-gpu --window-size=1920,1080` trên Linux/Windows; hỗ trợ `-Dheadless=false` khi demo trực quan trên máy local).
- **Báo cáo & Bằng chứng:**
  - Surefire XML/TXT: `target/surefire-reports/`
  - TestNG HTML/XML: `target/surefire-reports/emailable-report.html`, `index.html`, `testng-results.xml`
  - Ảnh chụp màn hình: `screenshots/` (gồm ảnh từng bước chính và ảnh `FAILED_<testName>.png` chụp tự động qua `ScreenshotListener`).

---

## 6. Tiêu chí nghiệm thu (Exit Criteria)

- 100% ca kiểm thử trong bộ `mvn test` (JUnit 5 Unit + Controller + Mock Integration) đạt `PASS` (`Failures = 0`, `Errors = 0`).
- 100% ca kiểm thử trong bộ `mvn test -Pe2e-testng` (Selenium POM + TestNG) đạt `PASS` trên Chrome Headless, không có lỗi HTTP 500/404 hay `ClassCastException`.
- File workflow `.github/workflows/test.yml` hợp lệ cú pháp YAML, chạy trọn vẹn cả 2 pha và luôn upload Artifacts (`if: always()`).
- Nhật ký hỗ trợ AI (`docs/ai-logs/01_test_design_ai.md`, `03_selenium_pom_ai.md`, `04_debug_logs_ai.md`, `05_code_review_ai.md`) đầy đủ và khớp với mã nguồn thực tế.
