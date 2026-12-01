# Nhật ký AI: Thiết Kế Selenium Page Object Model & TestNG Nâng Cao (Tuần 3 & Tuần 4 — Y4)

## 1. Ngữ cảnh & Mục tiêu
- **Dự án:** V-SPORT (chạy tự động qua Embedded Tomcat 10.1 `LocalServerLauncher` trên chế độ H2 + JSON Mock Mode).
- **Giai đoạn:** Tuần 3 (Selenium WebDriver 4 + Page Object Model + `WebDriverWait`) & Tuần 4 (`testng.xml`, `groups = "smoke"`, `dependsOnMethods`, `@DataProvider`, `ITestListener`, `screenshots/`).
- **Mục tiêu:** Tách toàn bộ locator DOM ra khỏi kịch bản kiểm thử theo kiến trúc **Page Object Model (POM)**, loại bỏ `Thread.sleep` cứng bằng Explicit Wait (`WebDriverWait`), áp dụng đầy đủ kỹ thuật TestNG nâng cao và tự động chụp ảnh màn hình lỗi vào `screenshots/`.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> **Prompt 1 (Xây dựng các lớp Page Object Model theo đúng DOM JSP của V-SPORT):**
> "Đọc các file JSP thực tế của V-SPORT (`index.jsp`, `manager/KhoDichVu.jsp`, `manager/common/sidebar.jsp`) để lấy đúng selector DOM. Hãy thiết kế gói `src/test/java/org/example/ui/pages/` gồm `BasePage`, `LoginPage`, `RegisterPage`, `CrudPage` sử dụng `WebDriverWait` (Explicit Wait) thay vì `Thread.sleep`."

> **Prompt 2 (Nâng cấp TestNG Framework & Listener tự động chụp ảnh lỗi):**
> "Refactor `VSportHeadlessE2ETest` gọi toàn bộ thao tác qua `LoginPage`, `RegisterPage`, `CrudPage`. Bổ sung `groups = "smoke"` và `"regression"`, `dependsOnMethods`, `@DataProvider` cho các bộ tài khoản hợp lệ/không hợp lệ, và tạo `org.example.ui.listeners.ScreenshotListener` cài đặt `ITestListener` để tự động chụp ảnh lưu vào `screenshots/` khi test fail; khai báo đầy đủ trong `testng.xml`."

## 3. Kết quả do AI sinh ra (Raw Output)
- AI sinh khung 4 lớp POM trong `src/test/java/org/example/ui/pages/`:
  - `BasePage`: giữ `WebDriver`, `WebDriverWait` (15s), các hàm dùng chung `openPath`, `waitVisible`, `waitClickable`, `type`, `click`.
  - `LoginPage`: quản lý `/` và tab `/?auth=login` (`#loginEmail`, `#loginPassword`, `#loginSubmitBtn`, `#successToast`, `#toastMessage`).
  - `RegisterPage`: quản lý tab đăng ký (`#regName`, `#regPhone`, `#regEmail`, `#regPassword`, `#regConfirmPassword`, `#agreeTerms`, `#registerSubmitBtn`) và đọc lỗi inline `#reg*Error`.
  - `CrudPage`: quản lý luồng **Create → Read/Search → Update → Delete** sản phẩm tại `/manager/kho-dich-vu` (`input[name='search']`, `#addModal`, `#editModal`, `#customConfirmSubmitBtn`).
- AI sinh `ScreenshotListener` (`implements ITestListener`), bổ sung `@DataProvider` (`invalidLoginData`, `validCustomerAccounts`), `groups = {"smoke"}` / `{"regression"}`, `dependsOnMethods` và file `testng.xml`.
- Tuy nhiên, khi chạy thử thật bằng `mvn test -Pe2e-testng` trên Chrome Headless, code gốc AI sinh gặp 3 lỗi thực tế:
  1. Bước xóa mềm trong `CrudPage` assert biến mất ngay sau khi click nên fail trước khi JS kịp submit form.
  2. Click nút submit trong modal dài (`#addModal`, `#editModal`) và checkbox `#agreeTerms` bị `ElementClickInterceptedException` ở màn hình Headless.
  3. Bước đăng nhập sai (`test02`) ban đầu chỉ kiểm tra URL không đổi, chưa xác minh nội dung toast lỗi thực tế.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Các điểm đã tự kiểm tra, sửa code và xác minh chạy xanh:**
  1. **Xử lý delay 1200ms ở hộp thoại xác nhận xóa (`KhoDichVu.jsp` + `sidebar.jsp`):** `confirmDelete()` mở `#customConfirmModal`, sau khi bấm `#customConfirmSubmitBtn` thì JS gọi `setTimeout(() => form.submit(), 1200)`. → Trong `CrudPage.deleteFirstProduct(...)`, bổ sung `wait.until(d -> !d.getPageSource().contains(expectedRemovedText))` kết hợp `waitVisible(SEARCH_INPUT)` thay vì `Thread.sleep()`.
  2. **Khắc phục `ElementClickInterceptedException` trong modal trên Headless 1920x1080:** Bổ sung `jsClick(By)` vào `BasePage` (cuộn phần tử vào viewport rồi kích hoạt sự kiện click chuẩn) cho các nút trong modal và checkbox `#agreeTerms`.
  3. **Siết chặt Assertion cho ca đăng nhập sai:** Bổ sung `LoginPage.waitForErrorToastMessage()` đợi `#successToast` có đồng thời class `active` và `error`, sau đó kiểm tra `#toastMessage` chứa đúng thông báo lỗi từ server.
  4. **Cấu hình `testng.xml` và đăng ký kép `ScreenshotListener`:** Đăng ký `ScreenshotListener` trong cả thẻ `<listeners>` của `testng.xml` và annotation `@Listeners(ScreenshotListener.class)` để đảm bảo chụp ảnh `screenshots/FAILED_<methodName>.png` hoạt động cả khi chạy từ Maven lẫn IDE.
- **Kết quả kiểm chứng:** `mvn test -Pe2e-testng` đạt **8/8 lượt chạy PASS (0 Failures, 0 Errors)**, sinh đầy đủ 12 ảnh minh chứng từ `screenshots/01_landing_page.png` đến `screenshots/10_crud_deleted.png` và chạy riêng nhóm smoke mượt mà bằng `mvn test -Pe2e-testng -Dgroups=smoke`.
