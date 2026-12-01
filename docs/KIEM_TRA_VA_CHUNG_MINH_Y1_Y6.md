# Kiểm tra & chứng minh tiến độ Y1–Y6 — V-SPORT (`SOF309_SD21308_TY00256_THKChau`)

- **Ngày cập nhật kiểm tra:** 2026-12-01 (19:48)
- **Thư mục làm việc:** `C:\Users\ASUS\Downloads\V-SPORT-main (1)\V-SPORT-main`
- **Nguyên tắc:** Chỉ đánh dấu **Đạt** cho các hạng mục có file thật và đã chạy kiểm chứng thành công trên máy cục bộ. Các hạng mục cần tài khoản GitHub / người thuyết trình thực hiện được tách rõ ở phần cuối.

---

## 0. Tóm tắt nhanh sau khi bổ sung & kiểm chứng lại

| Tuần | Đạt | Cần thao tác từ tài khoản cá nhân / ngoài code |
|---|---|---|
| **Tuần 1** | 4/5 (`src/main/`, `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`) | `git init` & push lên repo GitHub cá nhân để có lịch sử commit |
| **Tuần 2** | 5/5 (`controllers/DangNhapServletTest`, `@ParameterizedTest` + `@CsvSource`, `assertThrows`, `mvn test`, `01_test_design_ai.md`) | — |
| **Tuần 3** | 3/3 (`ui/pages/`: `BasePage`, `LoginPage`, `RegisterPage`, `CrudPage`; `WebDriverWait`; chạy Chrome local) | (Tùy chọn) Chạy lại với `-Dheadless=false` khi demo trực tiếp cho giảng viên |
| **Tuần 4** | 7/7 (`testng.xml`, `groups = "smoke"`, `dependsOnMethods`, `@DataProvider`, `ITestListener`, `screenshots/` 12 ảnh, `03_selenium_pom_ai.md`) | — |
| **Tuần 5** | 2/3 (`.github/workflows/test.yml` hợp lệ YAML chạy Chrome Headless + Upload Artifacts `if: always()`, `04_debug_logs_ai.md`) | Chụp ảnh tab **Actions** & **Artifacts** sau khi push lên GitHub |
| **Tuần 6** | 3/4 (Code review `05_code_review_ai.md`, rà soát đủ bộ `docs/ai-logs/`, đóng gói `SOF309_SD21308_TY00256_THKChau.zip`) | Slide thuyết trình (`.pptx`) |

---

## 1. Bằng chứng chạy kiểm thử thực tế (lúc 19:48 ngày 2026-12-01)

| Hạng mục | Lệnh chạy | Kết quả thực tế | Bằng chứng log / báo cáo |
|---|---|---|---|
| **Unit + Controller + Mock Integration (JUnit 5)** | `mvn test` | `Tests run: 267, Failures: 0, Errors: 0, Skipped: 0` — **`BUILD SUCCESS`** (exit 0) | `target/verify-unit.log`, `target/surefire-reports/TEST-*.xml` |
| **Selenium POM + TestNG E2E (Chrome Headless)** | `mvn test -Pe2e-testng` | `Tests run: 8, Failures: 0, Errors: 0, Skipped: 0` — **`BUILD SUCCESS`** (exit 0) | `target/verify-e2e.log`, `target/surefire-reports/emailable-report.html`, `testng-results.xml` |
| **Kiểm tra cú pháp YAML CI/CD** | Parse bằng SnakeYAML 2.2 | `YAML_VALID name=V-SPORT CI - Unit & Selenium Headless Tests jobs=[build-and-test] steps=9` | `.github/workflows/test.yml` |
| **Ảnh chụp màn hình UI E2E** | Sinh tự động trong lần chạy E2E | **12 file PNG** (Trang chủ, Đăng nhập sai/đúng, Đặt sân, Tài khoản, Giỏ hàng, Đăng ký validation, CRUD Create/Update/Delete) | `screenshots/01_landing_page.png` → `10_crud_deleted.png` |

---

## 2. Đối chiếu chi tiết từng tuần (Tuần 1 – Tuần 6)

### Tuần 1 — Đặc tả, Kế hoạch kiểm thử, Ca kiểm thử & Chạy local
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
|---|---|---|
| `src/main/` chạy local | ✅ **Đạt** | [LocalServerLauncher.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/mock/LocalServerLauncher.java) khởi chạy Tomcat 10.1 nhúng ở chế độ H2 + JSON Mock (`http://localhost:8080/`). Đã chứng minh đăng nhập thật `khach1`, `khach2`, `manager1` trong log E2E. |
| `docs/SPECIFICATIONS.md` | ✅ **Đạt** | [docs/SPECIFICATIONS.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/SPECIFICATIONS.md) (bản chi tiết 44 KB) |
| `docs/TEST_PLAN.md` | ✅ **Đạt** | [docs/TEST_PLAN.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/TEST_PLAN.md) (bản chi tiết 15 KB) |
| `docs/TEST_CASES.md` | ✅ **Đạt** | [docs/TEST_CASES.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/TEST_CASES.md) (bản chi tiết 51 KB) |
| Repo Git & lịch sử commit | ⚠️ **Cần bạn push** | Thư mục hiện chưa khởi tạo `.git` (tải dạng zip). Cần chạy `git init`, commit và push lên repo GitHub cá nhân. |

### Tuần 2 — Unit Test Controller/Service với JUnit 5
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
|---|---|---|
| `src/test/java/.../controllers/` | ✅ **Đạt** | [DangNhapServletTest.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/controllers/DangNhapServletTest.java) (20 test PASS: AJAX login, phone login, open-redirect, logout, exception). |
| `@ParameterizedTest` + `@CsvSource` | ✅ **Đạt** | 3 phương thức `@ParameterizedTest` + `@CsvSource` trong `DangNhapServletTest` (18 bộ dữ liệu) + `@ValueSource` trong `DanhGiaServiceTest`. |
| `assertThrows()` | ✅ **Đạt** | `DangNhapServletTest.doGetAndDoPost_nullRequestThrowsException` + 6 lớp Service/Util khác (`CourtPricingServiceTest`, `CheckoutSplitBillTest`, `PhoneUtilTest`, `PayOSConfigChallengeTest`, `PasswordResetChallengeTest`, `PageResultTest`). |
| `mvn test` | ✅ **Đạt** | **267/267 PASS** (`BUILD SUCCESS`). |
| `docs/ai-logs/01_test_design_ai.md` | ✅ **Đạt** | [01_test_design_ai.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/ai-logs/01_test_design_ai.md) |

### Tuần 3 — Selenium WebDriver & Page Object Model (POM)
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
|---|---|---|
| `ui/pages/BasePage.java` | ✅ **Đạt** | [BasePage.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/ui/pages/BasePage.java) (đóng gói `WebDriver`, `WebDriverWait`, `waitForPageReady()`, `type()`, `click()`, `jsClick()`). |
| `ui/pages/LoginPage.java` | ✅ **Đạt** | [LoginPage.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/ui/pages/LoginPage.java) |
| `ui/pages/RegisterPage.java` | ✅ **Đạt** | [RegisterPage.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/ui/pages/RegisterPage.java) |
| `ui/pages/CrudPage.java` | ✅ **Đạt** | [CrudPage.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/ui/pages/CrudPage.java) (thao tác Create → Read/Search → Update → Delete sản phẩm trên `/manager/kho-dich-vu`). |
| `WebDriverWait` & chạy Chrome local | ✅ **Đạt** | Đã chạy thực tế trên Chrome 158 cục bộ (`HeadlessChrome/158.0.0.0`); khi cần trình chiếu mở cửa sổ Chrome thật chạy `mvn test -Pe2e-testng -Dheadless=false`. |

### Tuần 4 — TestNG nâng cao & Ảnh chụp màn hình
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
|---|---|---|
| `testng.xml` | ✅ **Đạt** | [testng.xml](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/testng.xml) (khai báo `<listeners>` và `<groups>` gồm `smoke`, `regression`). |
| `groups = "smoke"` | ✅ **Đạt** | `VSportHeadlessE2ETest`: `test01`, `test02`, `test03` thuộc `groups = {"smoke"}`; chạy riêng bằng `mvn test -Pe2e-testng -Dgroups=smoke`. |
| `dependsOnMethods` | ✅ **Đạt** | `test04_customerPagesRenderMockData` khai báo `dependsOnMethods = {"test03_loginValidCustomerAccounts"}`. |
| `@DataProvider` | ✅ **Đạt** | `invalidLoginData` (2 bộ dữ liệu sai) và `validCustomerAccounts` (`khach2`, `khach1`) trong [VSportHeadlessE2ETest.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/e2e/VSportHeadlessE2ETest.java). |
| `ITestListener` | ✅ **Đạt** | [ScreenshotListener.java](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/src/test/java/org/example/ui/listeners/ScreenshotListener.java) cài đặt `ITestListener`, tự động chụp `screenshots/FAILED_<method>.png` trong `onTestFailure` (đã xác minh hoạt động thực tế trong quá trình debug). |
| `screenshots/` | ✅ **Đạt** | 12 file PNG (`01_landing_page.png` → `10_crud_deleted.png`). |
| `docs/ai-logs/03_selenium_pom_ai.md` | ✅ **Đạt** | [03_selenium_pom_ai.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/ai-logs/03_selenium_pom_ai.md) |

### Tuần 5 — CI/CD GitHub Actions & Nhật ký Debug AI
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
|---|---|---|
| `.github/workflows/test.yml` | ✅ **Đạt (cấu hình)** | [test.yml](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/.github/workflows/test.yml): `ubuntu-latest`, JDK 17, `browser-actions/setup-chrome@v1` (Headless), chạy cả JUnit 5 và Selenium/TestNG, `actions/upload-artifact@v4` với `if: always()`. |
| `docs/ai-logs/04_debug_logs_ai.md` | ✅ **Đạt** | [04_debug_logs_ai.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/ai-logs/04_debug_logs_ai.md) |
| Bằng chứng chạy thật trên GitHub | ⚠️ **Cần bạn push** | Sau khi push lên GitHub, vào tab **Actions** kiểm tra workflow xanh và tải artifact `vsport-test-reports-and-screenshots`. |

### Tuần 6 — Code Review, Đóng gói `.zip` & Thuyết trình
| Mục | Trạng thái | Đường dẫn / Bằng chứng cụ thể |
|---|---|---|
| Code review / tối ưu (Y6) | ✅ **Đạt** | [05_code_review_ai.md](file:///C:/Users/ASUS/Downloads/V-SPORT-main%20(1)/V-SPORT-main/docs/ai-logs/05_code_review_ai.md) |
| Rà soát `docs/ai-logs/` | ✅ **Đạt** | Đầy đủ 4 file: `01_test_design_ai.md`, `03_selenium_pom_ai.md`, `04_debug_logs_ai.md`, `05_code_review_ai.md`. |
| File `.zip` nộp bài | ✅ **Đạt** | `SOF309_SD21308_TY00256_THKChau.zip` ở thư mục gốc (đã loại bỏ `target/`, `.m2repo/`, `logs/`, giữ nguyên mã nguồn, test, docs, workflow, `screenshots/`). |
| Slide thuyết trình | ⚠️ **Cần bạn làm** | Chưa có file `.pptx` — có thể lấy trực tiếp số liệu và ảnh `screenshots/` từ báo cáo này để dựng slide. |

---

## 3. Lệnh tự chạy lại để biểu diễn trước giảng viên

```powershell
# 1. Chạy toàn bộ Unit + Controller + Mock Integration Tests (267 test)
mvn test

# 2. Chạy toàn bộ Selenium POM + TestNG E2E ở chế độ Chrome Headless (8 lượt chạy, có CRUD)
mvn test -Pe2e-testng

# 3. Chỉ chạy nhóm smoke (Trang chủ + Đăng nhập)
mvn test -Pe2e-testng -Dgroups=smoke

# 4. Chạy mở cửa sổ Chrome thật để demo trực quan
mvn test -Pe2e-testng -Dheadless=false
```
