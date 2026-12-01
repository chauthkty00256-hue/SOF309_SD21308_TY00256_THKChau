# Nhật Ký AI — Thiết Kế Selenium Page Object Model & TestNG Nâng Cao (Tuần 3 & Tuần 4 — Y3, Y4)

- **Giai đoạn:** Tuần 3 (Selenium + POM + `WebDriverWait`) & Tuần 4 (`testng.xml`, `groups = "smoke"`, `dependsOnMethods`, `@DataProvider`, `ITestListener`, `screenshots/`)
- **Mục tiêu:** Chuyển toàn bộ kiểm thử giao diện từ thao tác trực tiếp `By.id(...)` sang kiến trúc **Page Object Model (POM)** chuẩn hóa, áp dụng đầy đủ các tính năng TestNG nâng cao và tự động chụp ảnh màn hình lỗi.

---

## 1. Prompt đã sử dụng với AI

> **Prompt 1 (Xây dựng kiến trúc Page Object Model):**
> "Đọc các file JSP thực tế của V-SPORT (`index.jsp`, `manager/KhoDichVu.jsp`, `manager/common/sidebar.jsp`) để lấy đúng selector DOM. Hãy thiết kế gói `src/test/java/org/example/ui/pages/` gồm `BasePage`, `LoginPage`, `RegisterPage`, `CrudPage` sử dụng `WebDriverWait` (Explicit Wait) thay vì `Thread.sleep` cứng."

> **Prompt 2 (Tích hợp TestNG nâng cao & ScreenshotListener):**
> "Refactor `VSportHeadlessE2ETest` gọi toàn bộ thao tác qua `LoginPage`, `RegisterPage`, `CrudPage`. Bổ sung `groups = "smoke"` và `"regression"`, `dependsOnMethods`, `@DataProvider` cho các bộ tài khoản hợp lệ/không hợp lệ, và tạo `org.example.ui.listeners.ScreenshotListener` cài đặt `ITestListener` để chụp ảnh lỗi tự động lưu vào `screenshots/` khi fail; đăng ký trong `testng.xml`."

---

## 2. Cấu trúc POM & TestNG đã triển khai

### 2.1. Page Objects (`src/test/java/org/example/ui/pages/`)
| Lớp | Trách nhiệm & Locator chính |
|---|---|
| `BasePage` | Giữ `WebDriver`, `WebDriverWait` (15s), cung cấp `openPath`, `waitVisible`, `waitClickable`, `waitPresent`, `type`, `click`, `jsClick`. |
| `LoginPage` | Quản lý trang chủ `/` và tab đăng nhập `/?auth=login` (`#loginEmail`, `#loginPassword`, `#loginSubmitBtn`, `#successToast`, `#toastMessage`), hỗ trợ chờ toast lỗi thực tế `waitForErrorToastMessage()` và chờ điều hướng `waitUntilRedirectedAwayFromLogin()`. |
| `RegisterPage` | Quản lý tab đăng ký (`#regName`, `#regPhone`, `#regEmail`, `#regPassword`, `#regConfirmPassword`, `#agreeTerms`, `#registerSubmitBtn`) và đọc trạng thái hiển thị các lỗi inline `#reg*Error`. |
| `CrudPage` | Quản lý trọn chu trình **CRUD** tại `/manager/kho-dich-vu`: tìm kiếm (`input[name='search']`), thêm mới (`#addModal`), chỉnh sửa (`#editModal`), xóa mềm qua hộp thoại xác nhận (`#customConfirmSubmitBtn`). |

### 2.2. TestNG nâng cao & `ITestListener`
- **`ScreenshotListener` (`src/test/java/org/example/ui/listeners/ScreenshotListener.java`):** Cài đặt `org.testng.ITestListener`, tự động lấy `WebDriver` từ `ITestResult.getInstance()` qua `getDriver()` và chụp ảnh `screenshots/FAILED_<methodName>.png` trong `onTestFailure()`. Đăng ký đồng thời bằng `@Listeners(ScreenshotListener.class)` và thẻ `<listeners>` trong `testng.xml`.
- **Groups (`smoke` & `regression`):** Các kiểm thử sống còn (trang chủ, đăng nhập sai/đúng) gắn `groups = {"smoke"}`; các luồng sâu (trang khách hàng, validation đăng ký, CRUD sản phẩm quản lý) gắn `groups = {"regression"}`. Có thể chạy nhanh chỉ nhóm smoke bằng `mvn test -Pe2e-testng -Dgroups=smoke`.
- **`@DataProvider`:**
  - `invalidLoginData`: kiểm thử nhiều trường hợp đăng nhập sai (sai mật khẩu, email không tồn tại) và xác nhận nội dung toast lỗi `#toastMessage`.
  - `validCustomerAccounts`: kiểm thử tuần tự nhiều tài khoản khách hàng (`khach2@vsport.vn`, `khach1@vsport.vn`).
- **`dependsOnMethods`:** `test04_customerPagesRenderMockData` phụ thuộc vào `test03_loginValidCustomerAccounts` để chỉ kiểm tra các trang yêu cầu phiên đăng nhập khi bước đăng nhập thành công.

---

## 3. Lỗi gặp phải trong quá trình triển khai POM & Cách khắc phục

1. **Modal xóa mềm trên `KhoDichVu.jsp` dùng confirm tùy biến có delay 1200ms:**
   - *Nguyên nhân:* `confirmDelete()` mở `#customConfirmModal` (định nghĩa trong `manager/common/sidebar.jsp`), sau khi nhấn `#customConfirmSubmitBtn` thì JS chờ `setTimeout(() => form.submit(), 1200)`.
   - *Cách xử lý:* Trong `CrudPage.deleteFirstProduct(...)`, thay vì assert ngay sau khi click, sử dụng `wait.until(d -> !d.getPageSource().contains(expectedRemovedText))` kết hợp `waitVisible(SEARCH_INPUT)` để chờ đúng đến khi form submit xong và trang tải lại.
2. **Nút submit bị che/cuộn ngoài viewport ở chế độ Headless 1920x1080 trên modal dài:**
   - *Cách xử lý:* Cung cấp phương thức `jsClick(By)` trong `BasePage` cho các nút nằm bên trong modal (`#addModal`, `#editModal`, `#customConfirmModal`) và checkbox `#agreeTerms` để tránh lỗi `ElementClickInterceptedException` khi chạy trên Linux Headless.
3. **Assert đăng nhập sai ban đầu chỉ kiểm tra URL chưa chặt:**
   - *Cách xử lý:* Bổ sung `LoginPage.waitForErrorToastMessage()` đợi `#successToast` có đồng thời class `active` và `error`, sau đó xác nhận nội dung `#toastMessage` chứa thông báo lỗi thực tế.
