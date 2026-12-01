# Nhật Ký AI — Code Review & Tối Ưu Hóa Kiểm Thử (Tuần 6 — Y6)

- **Giai đoạn:** Tuần 6 (Code Review, Tối ưu ổn định hóa kiểm thử tự động & Đóng gói nghiệm thu)
- **Phạm vi rà soát:** Toàn bộ tầng giả lập H2 (`org.example.mock.*`), cấu hình Maven (`pom.xml`), bộ Unit/Controller Test (`src/test/java/org/example/controllers/`, `service/`, `util/`), bộ Selenium POM + TestNG (`ui/pages/`, `ui/listeners/`, `e2e/`), và CI/CD (`.github/workflows/test.yml`).

---

## 1. Các vấn đề chất lượng phát hiện qua Code Review & Cách tối ưu

| STT | Hạng mục phát hiện | Nguyên nhân | Tối ưu đã áp dụng |
|---|---|---|---|
| **1** | **Lệch ClassLoader trên Tomcat nhúng (`ClassCastException`)** | `ParallelWebappClassLoader` nạp bản sao `TaiKhoan` khác với bản Hibernate nạp từ `app` classloader | Bật parent-first delegation (`WebappLoader.setDelegate(true)`) trong `LocalServerLauncher.java` |
| **2** | **Lệch Schema H2 Mock so với Entity JPA / Native SQL** | Thiếu cột `RequiresRefundReview`, sai tên `Status`→`TrangThai` (`SanQRTokenHistory`), `ChiTietID`→`ChiTietKeoID` (`ChiTietGhepKeo`), thiếu `UNIQUE` trên `SanQR` | Đồng bộ DDL tại `MockSchemaInitializer.java`, loại bỏ hoàn toàn mọi `JdbcSQLSyntaxErrorException` khi chạy test |
| **3** | **Treo tiến trình Mockito `byte-buddy-agent` trên JDK 21 & tương thích JDK 17** | Self-attach động bị chặn/cảnh báo trên JDK 21; cờ `-XX:+EnableDynamicAgentLoading` cần an toàn trên JDK 17 | Truyền tường minh `-XX:+IgnoreUnrecognizedVMOptions -XX:+EnableDynamicAgentLoading -javaagent:...` trong `pom.xml` |
| **4** | **Xung đột Maven Surefire Provider (JUnit 5 vs TestNG)** | Khai báo cả `surefire-junit-platform` và `surefire-testng` ở `<build>` chung khiến `-Pe2e-testng` chạy lặp lại toàn bộ unit test | Tách 2 profile độc lập: `unit-junit5` (`activeByDefault=true`) và `e2e-testng` |
| **5** | **Chrome 158 Password Manager làm rỗng `sendKeys()` sau lần đăng nhập đầu tiên** | Sau khi `khach2` đăng nhập thành công, bubble quản lý mật khẩu của Chrome chiếm tiêu điểm bàn phím khiến `sendKeys` ở ca sau trả `value=""` | Tắt `credentials_enable_service` / `profile.password_manager_enabled` trong `ChromeOptions`, bổ sung `waitForPageReady()` (`document.readyState === "complete"`) và fallback JS `value` + dispatch `input`/`change` trong `BasePage.type()` |
| **6** | **Kiểm tra đăng nhập sai ban đầu chưa đủ chặt** | `test02` ban đầu chỉ kiểm tra URL không đổi | Bổ sung `LoginPage.waitForErrorToastMessage()` kiểm tra `#successToast.active.error` và xác nhận nội dung thông báo lỗi thực tế trong `#toastMessage` |
| **7** | **Cảnh báo phiên bản động `RELEASE` trong `pom.xml`** | `org.jetbrains:annotations` dùng `<version>RELEASE</version>` bị Maven cảnh báo deprecated | Cố định phiên bản `<version>26.1.0</version>` |

---

## 2. Kết quả rà soát cuối cùng (2026-12-01)

- **JUnit 5 Unit + Controller + Mock Integration (`mvn test`):** **267 tests run, 0 Failures, 0 Errors, 0 Skipped** (`BUILD SUCCESS`).
- **Selenium POM + TestNG Headless E2E (`mvn test -Pe2e-testng`):** **8 test executions (6 methods + `@DataProvider`), 0 Failures, 0 Errors, 0 Skipped** (`BUILD SUCCESS`), bao phủ trọn vòng đời **Login → Customer Pages → Register Validation → Manager CRUD (Create/Read/Update/Delete)** và tạo 12 ảnh bằng chứng trong `screenshots/`.
- **Bộ nhật ký AI (`docs/ai-logs/`):** Đầy đủ 4 file thống nhất định dạng:
  - `01_test_design_ai.md`
  - `03_selenium_pom_ai.md`
  - `04_debug_logs_ai.md`
  - `05_code_review_ai.md`
- **Workflow CI/CD (`.github/workflows/test.yml`):** Hợp lệ cú pháp YAML (9 steps, `ubuntu-latest`, Chrome Headless, `actions/upload-artifact@v4` với `if: always()`).
