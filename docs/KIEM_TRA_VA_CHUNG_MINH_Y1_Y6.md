# Kiểm tra & chứng minh tiến độ Y1–Y6 — V-SPORT (`SOF309_SD21308_TY00256_THKChau`)

- **Ngày cập nhật kiểm tra:** 2026-12-02 (10:25)
- **Repository GitHub:** `https://github.com/chauthkty00256-hue/SOF309_SD21308_TY00256_THKChau`
- **Nguyên tắc:** Chỉ đánh dấu **Đạt** cho các hạng mục có file thật và đã chạy kiểm chứng thành công.

---

## 0. Tóm tắt nhanh trạng thái Y1–Y6

| Tuần | Đạt | Ghi chú / Thao tác khi bảo vệ |
| :--- | :--- | :--- |
| **Tuần 1 (Y1 & Y2)** | **5/5** (`src/main/`, chạy mượt trên Smart Tomcat 11 & `LocalServerLauncher`, repo GitHub `SOF309_SD21308_TY00256_THKChau`, `CAI_DAT_VA_TRIEN_KHAI.md`, `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`, `01_test_design_ai.md`) | — |
| **Tuần 2 (Y3)** | **5/5** (`com.poly.sof309.controllers.DangNhapServletControllerTest` & `org.example.controller.*`, `@ParameterizedTest` + `@CsvSource`, `assertThrows`, `@Timeout`, `mvn test` PASS `0 Skipped`, `02_junit_script_ai.md`) | — |
| **Tuần 3 (Y4 - P1)** | **3/3** (`ui/pages/`: `BasePage`, `LoginPage`, `RegisterPage`, `CrudPage`; `LoginTest` chạy thật; `WebDriverWait`/`FluentWait` không `Thread.sleep`) | Dùng `-Dheadless=false` khi demo trực tiếp trước giảng viên |
| **Tuần 4 (Y4 - P2)** | **7/7** (`testng.xml` chạy đủ 4 lớp UI: `VSportHeadlessE2ETest`, `LoginTest`, `AuthDataDrivenTestNGTest`, `ManagerCrudFlowTestNGTest`; `groups`, `dependsOnMethods`, `@DataProvider`, `ITestListener`, `screenshots/`, `03_selenium_pom_ai.md`) | — |
| **Tuần 5 (Y5 & Y6)** | **3/3** (`.github/workflows/test.yml` chạy Chrome Headless + Upload Artifacts `if: always()`, `04_debug_logs_ai.md`, `05_github_actions_ai.md`) | Push bản cập nhật cuối lên GitHub & xác nhận tab **Actions** xanh |
| **Tuần 6 (Y6)** | **3/3 (trên Repo)** (`06_code_review_ai.md`, đủ **6/6** file trong `docs/ai-logs/`, `.gitignore` & tài liệu sạch link) | Nộp file `.zip` & Slide thuyết trình riêng trên Google Classroom / LMS |

---

## 1. Bằng chứng chạy kiểm thử thực tế (2026-12-01 – 2026-12-02)

| Hạng mục | Lệnh / Cách chạy | Kết quả thực tế | Bằng chứng log / báo cáo |
| :--- | :--- | :--- | :--- |
| **Khởi chạy Web cục bộ (H2 Mock Mode)** | Smart Tomcat 11 (`http://localhost:8080/Backend_java`) & `LocalServerLauncher` | Khởi động `7746 ms`, nạp 6 tài khoản mẫu, `DatSanServlet` & `JPAUtil` hoạt động ổn định | Console Tomcat 11 (02/12/2026) |
| **Unit + Controller + Mock Integration (JUnit 5)** | `mvn test` | `Tests run: 369, Failures: 0, Errors: 0, Skipped: 0` — **`BUILD SUCCESS`** (exit 0) | `target/surefire-reports/TEST-*.xml` |
| **Selenium POM + TestNG E2E (Chrome Headless)** | `mvn test -Pe2e-testng` | `Tests run: 23, Failures: 0, Errors: 0, Skipped: 0` — **`BUILD SUCCESS`** (exit 0; chạy đủ 4 lớp UI trong `testng.xml`) | `target/surefire-reports/emailable-report.html`, `testng-results.xml` |
| **Kiểm tra cú pháp YAML CI/CD** | `.github/workflows/test.yml` | Hợp lệ 100% (`ubuntu-latest`, JDK 17 Temurin, `browser-actions/setup-chrome@v1`, 9 bước) | `.github/workflows/test.yml` |
| **Ảnh chụp màn hình UI E2E** | Sinh tự động trong lần chạy E2E | **12 file PNG** (Trang chủ, Đăng nhập sai/đúng, Đặt sân, Tài khoản, Giỏ hàng, Đăng ký validation, CRUD Create/Update/Delete). Ảnh lỗi `FAILED_*.png` chỉ sinh ra khi có test fail (lần chạy cuối không có test fail nên không có ảnh lỗi). | `screenshots/01_landing_page.png` → `10_crud_deleted.png` |

---

## 2. Đối chiếu chi tiết từng tuần (Tuần 1 – Tuần 6)

### Tuần 1 — Khởi tạo Repo, Đặc tả, Kế hoạch & Bộ Test Cases (Y1 & Y2)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
| :--- | :---: | :--- |
| Repo GitHub chuẩn tên | ✅ **Đạt** | `origin -> https://github.com/chauthkty00256-hue/SOF309_SD21308_TY00256_THKChau.git` |
| `src/main/` chạy local | ✅ **Đạt** | `src/test/java/org/example/mock/LocalServerLauncher.java` khởi chạy Tomcat 10.1 nhúng ở chế độ H2 + JSON Mock (`http://localhost:8080/`). |
| Hướng dẫn triển khai & chạy local | ✅ **Đạt** | `docs/CAI_DAT_VA_TRIEN_KHAI.md` (giữ nguyên `README.md` gốc của giảng viên). |
| `docs/SPECIFICATIONS.md` | ✅ **Đạt** | `docs/SPECIFICATIONS.md` (đặc tả chi tiết 4 vai trò & quy tắc BR/NFR). |
| `docs/TEST_PLAN.md` | ✅ **Đạt** | `docs/TEST_PLAN.md` (chiến lược EP/BVA/RBAC, Entry/Exit Criteria, rủi ro R-01..R-05). |
| `docs/TEST_CASES.md` | ✅ **Đạt** | `docs/TEST_CASES.md` (91 test cases truy vết trực tiếp BR/NFR và `vsport-mock-data.json`). |
| `docs/ai-logs/01_test_design_ai.md` | ✅ **Đạt** | Nhật ký dùng AI + RAG sinh Test Plan & Test Cases theo mẫu 4 mục. |

### Tuần 2 — Unit Test Controller/Service với JUnit 5 (Y3)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
| :--- | :---: | :--- |
| Controller Unit Tests | ✅ **Đạt** | `src/test/java/com/poly/sof309/controllers/DangNhapServletControllerTest.java` (20 test PASS, gắn mã `TC_AUTH_*`, `@Timeout(5s)`, khớp `mvn test -Dtest=*ControllerTest`) và gói `src/test/java/org/example/controller/` (`DangNhapControllerTest`, `DangKyControllerTest`, `KhoDichVuManagerControllerTest`, `QuanLySanAndKhuyenMaiControllerTest`, `ApDungKhuyenMaiControllerTest`, `QuanLyNguoiDungAdminControllerTest`). |
| `@ParameterizedTest` + `@CsvSource` | ✅ **Đạt** | 3 phương thức `@ParameterizedTest` + `@CsvSource` trong `DangNhapServletControllerTest` (18 bộ dữ liệu), nhiều `@CsvSource` trong `org.example.controller.*` và `@ValueSource` trong `DanhGiaServiceTest`. |
| `assertThrows()` & `@Timeout` | ✅ **Đạt** | `assertThrows()` trong `DangNhapServletControllerTest` và 6 lớp Service/Util; `@Timeout(5s)` trên toàn bộ các lớp Controller Test. |
| `mvn test` | ✅ **Đạt** | **369 tests run, 0 Failures, 0 Errors, 0 Skipped** (`BUILD SUCCESS`). |
| `docs/ai-logs/02_junit_script_ai.md` | ✅ **Đạt** | Nhật ký AI viết Unit Test JUnit 5 + Mockito (theo đúng mẫu 4 mục). |

### Tuần 3 — Selenium WebDriver & Page Object Model (Y4 - P1)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
| :--- | :---: | :--- |
| `ui/pages/BasePage.java` | ✅ **Đạt** | `src/test/java/org/example/ui/pages/BasePage.java` (`WebDriver`, `WebDriverWait`, `waitForPageReady()`, `type()`, `click()`, `jsClick()`). |
| `ui/pages/LoginPage.java` | ✅ **Đạt** | `src/test/java/org/example/ui/pages/LoginPage.java` |
| `ui/pages/RegisterPage.java` | ✅ **Đạt** | `src/test/java/org/example/ui/pages/RegisterPage.java` |
| `ui/pages/CrudPage.java` | ✅ **Đạt** | `src/test/java/org/example/ui/pages/CrudPage.java` (Create → Read/Search → Update → Delete sản phẩm trên `/manager/kho-dich-vu`). |
| `WebDriverWait` & chạy Chrome local | ✅ **Đạt** | Chạy ổn định ở cả chế độ Headless và GUI (`mvn test -Pe2e-testng -Dheadless=false`). |

### Tuần 4 — TestNG nâng cao & Ảnh chụp màn hình (Y4 - P2)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
| :--- | :---: | :--- |
| `testng.xml` | ✅ **Đạt** | `testng.xml` (khai báo `<listeners>` và `<groups>` gồm `smoke`, `regression`). |
| `groups = "smoke"` | ✅ **Đạt** | `VSportHeadlessE2ETest`: `test01`, `test02`, `test03` thuộc `groups = {"smoke"}`; chạy riêng bằng `mvn test -Pe2e-testng -Dgroups=smoke`. |
| `dependsOnMethods` | ✅ **Đạt** | `test04_customerPagesRenderMockData` khai báo `dependsOnMethods = {"test03_loginValidCustomerAccounts"}`. |
| `@DataProvider` | ✅ **Đạt** | `invalidLoginData` và `validCustomerAccounts` trong `VSportHeadlessE2ETest.java`. |
| `ITestListener` | ✅ **Đạt** | `src/test/java/org/example/ui/listeners/ScreenshotListener.java` tự động chụp `screenshots/FAILED_<method>.png` trong `onTestFailure`. |
| `screenshots/` | ✅ **Đạt** | 12 file PNG (`01_landing_page.png` → `10_crud_deleted.png`). Cơ chế chụp ảnh lỗi `FAILED_*.png` của `ITestListener` chỉ kích hoạt khi có test fail. |
| `docs/ai-logs/03_selenium_pom_ai.md` | ✅ **Đạt** | Nhật ký AI thiết kế POM & TestNG nâng cao theo mẫu 4 mục. |

### Tuần 5 — CI/CD GitHub Actions & Nhật ký Debug AI (Y5 & Y6)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
| :--- | :---: | :--- |
| `.github/workflows/test.yml` | ✅ **Đạt** | `ubuntu-latest`, JDK 17, `browser-actions/setup-chrome@v1` (Headless), chạy cả JUnit 5 và Selenium/TestNG, `actions/upload-artifact@v4` với `if: always()`. |
| `docs/ai-logs/04_debug_logs_ai.md` | ✅ **Đạt** | Nhật ký phân tích 6 lỗi stack trace thực tế & hướng khắc phục. |
| `docs/ai-logs/05_github_actions_ai.md` | ✅ **Đạt** | Nhật ký AI thiết kế & tối ưu workflow CI/CD GitHub Actions. |

### Tuần 6 — Code Review & Đủ 6/6 file AI-Logs (Y6)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
| :--- | :---: | :--- |
| Code review / tối ưu | ✅ **Đạt** | `docs/ai-logs/06_code_review_ai.md` (tổng hợp 10 hạng mục tối ưu kỹ thuật & rà soát lần cuối trước khi nộp). |
| Đủ **6/6** file `docs/ai-logs/` | ✅ **Đạt** | `01_test_design_ai.md`, `02_junit_script_ai.md`, `03_selenium_pom_ai.md`, `04_debug_logs_ai.md`, `05_github_actions_ai.md`, `06_code_review_ai.md`. |
| Slide & file `.zip` nộp bài | 📝 **Nộp riêng LMS** | Đã loại khỏi repo Git để giữ repo gọn nhẹ; nộp kèm trên Google Classroom / LMS theo yêu cầu giảng viên. |

---

## 3. Lệnh chạy lại để demo trước giảng viên

```powershell
# 1. Chạy toàn bộ Unit + Controller + Mock Integration Tests (370 test)
mvn test

# 2. Chạy toàn bộ Selenium POM + TestNG E2E ở chế độ Chrome Headless (8 lượt chạy, có CRUD)
mvn test -Pe2e-testng

# 3. Chỉ chạy nhóm smoke (Trang chủ + Đăng nhập)
mvn test -Pe2e-testng -Dgroups=smoke

# 4. Chạy mở cửa sổ Chrome thật để demo trực quan
mvn test -Pe2e-testng -Dheadless=false
```
