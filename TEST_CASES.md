# TEST CASES — Danh sách Ca kiểm thử Chi tiết V-SPORT

Tài liệu này ánh xạ trực tiếp các ca kiểm thử thiết kế tới mã nguồn kiểm thử tự động trong `src/test/java/`.

---

## 1. Nhóm Unit Test — Controller (`src/test/java/org/example/controllers/DangNhapServletTest.java`)

| Mã TC | Chức năng | Kỹ thuật | Dữ liệu đầu vào | Kết quả mong đợi | Class / Method ánh xạ |
|---|---|---|---|---|---|
| **TC-CTRL-01** | Đăng nhập AJAX (nhiều bộ hợp lệ & không hợp lệ) | `@ParameterizedTest` + `@CsvSource` | `khach1@vsport.vn / 123456` (true, role=3); `manager1@vsport.vn / 123456` (true, role=2); `staff1@vsport.vn / 123456` (true, role=4); `admin@vsport.vn / 123456` (true, role=1); `khach1@vsport.vn / sai123` (false); `notfound@vsport.vn / 123456` (false); `"" / 123456` (false) | Trả JSON `{"success": true, "redirectUrl": ...}` và lưu `user`, `roleId`, `accountId` vào `HttpSession` khi đúng; trả `{"success": false, "loi": ...}` khi sai | `DangNhapServletTest.doPost_ajaxLoginParameterized` |
| **TC-CTRL-02** | Đăng nhập AJAX bằng số điện thoại | `@ParameterizedTest` + `@CsvSource` | `0901000003 / 123456` (true); `+84901000003 / 123456` (true); `0901000003 / wrong` (false); `0999999999 / 123456` (false) | Chuẩn hóa SĐT, xác thực BCrypt đúng, trả JSON `success` tương ứng | `DangNhapServletTest.doPost_phoneLoginParameterized` |
| **TC-CTRL-03** | Chống Open-Redirect ở `doGet` | `@ParameterizedTest` + `@CsvSource` | `redirect=/customer/dat-san` (cho phép); `redirect=//evil.com` (bị loại); `redirect=https://evil.com` (bị loại) | Chỉ giữ tham số `redirect` nội bộ hợp lệ bắt đầu bằng `/` và không bắt đầu bằng `//` | `DangNhapServletTest.doGet_sanitizesRedirectUrl` |
| **TC-CTRL-04** | Xử lý `doGet` khi `action=logout` | Unit Test (Mockito) | `action=logout` | Chuyển hướng về `/logout` | `DangNhapServletTest.doGet_logoutActionRedirectsToLogout` |
| **TC-CTRL-05** | Kiểm thử ngoại lệ tham số null | `assertThrows()` | `doGet(null, resp)` và `doPost(null, resp)` | Ném `NullPointerException` rõ ràng, không nuốt lỗi âm thầm | `DangNhapServletTest.doGetAndDoPost_nullRequestThrowsException` |

---

## 2. Nhóm Unit Test — Service & Utility (`src/test/java/org/example/service/**`, `util/**`)

| Mã TC | Chức năng | Kỹ thuật | Dữ liệu đầu vào tiêu biểu | Kết quả mong đợi | Class / Method ánh xạ |
|---|---|---|---|---|---|
| **TC-SRV-01** | Đánh giá sân — số sao ngoài biên | `@ParameterizedTest` + `@ValueSource` | `stars ∈ {0, -1, 6, 100}` | Từ chối đánh giá (`success=false`), không gọi `dao.insert()` | `DanhGiaServiceTest.submitReview_invalidStarsRejected` |
| **TC-SRV-02** | Đánh giá sân — chưa hoàn thành / trùng / rỗng | Unit Test (Mockito) | Booking chưa hoàn thành, sai chủ sở hữu, đã đánh giá, comment `""` | Trả `success=false`, đảm bảo không ghi DB | `DanhGiaServiceTest` (11 test) |
| **TC-SRV-03** | Tách hóa đơn dịch vụ tại quầy | Unit Test + `assertThrows` | Sản phẩm đủ/thiếu tồn kho, lỗi hệ thống timeout | Trả `splitHoaDonId` khi thành công, giữ thông báo lỗi hợp lệ khi thất bại | `ServiceBillSeparationServiceTest`, `CheckoutSplitBillTest` |
| **TC-SRV-04** | Tính giá sân theo khung giờ có đèn | Unit Test + `assertThrows` | Khung giờ trước/sau `17:30`, giờ kết thúc <= giờ bắt đầu | Tính đúng `GiaKhongDen` / `GiaCoDen`; ném ngoại lệ khi khung giờ sai | `CourtPricingServiceTest` (8 test) |
| **TC-SRV-05** | Hủy đặt sân, hoàn tiền & bảo mật hoàn tiền | Unit Test (Mockito) | Các mốc thời gian trước giờ chơi, trạng thái đơn, yêu cầu trùng | Tính đúng mức hoàn, chặn yêu cầu trùng lặp & sai chủ sở hữu | `BookingCancellationServiceEligibilityTest`, `CancelDecisionTest`, `CancellationPreviewUnitTest`, `RefundSecurityTest`, `RefundServiceTest` |
| **TC-SRV-06** | Check-in, Gia hạn & No-Show | Unit Test | Thời gian check-in sớm/đúng/trễ, quá hạn No-Show | Cho phép/từ chối đúng cửa sổ thời gian nghiệp vụ | `CheckInWindowTest`, `BookingExtensionServiceTest`, `NoShowEligibilityTest` |
| **TC-SRV-07** | Mã QR bảo mật theo sân (`SanQR`) | Integration Test (H2) | Tạo, vô hiệu hóa, bật lại, tạo lại (`regenerate`), quét đồng thời 5–6 luồng | UUID v4, `ShortCode` unique, mã cũ thành `REVOKED`, chỉ Manager đúng cơ sở thao tác, DTO lỗi không lộ `sanId`/token | `SanQRManagerFeatureTest` (8 test), `SanQRServiceSmokeTest` (24 test) |
| **TC-SRV-08** | Điểm uy tín, Khuyến mãi, Thông báo, Reset mật khẩu | Unit Test + `assertThrows` | Điểm vượt `[0..100]`, mã KM hết hạn, OTP reset sai/quá hạn, rate-limit | Clamp điểm đúng biên, chặn KM/OTP không hợp lệ, áp rate-limit | `CustomerReputationServiceClampTest`, `KhuyenMaiServiceTest`, `NotificationServiceTest`, `PasswordResetChallengeTest`, `SimpleRateLimiterTest` |
| **TC-UTL-01** | Tiện ích phân trang, SĐT, che bí mật, VietQR | Unit Test + `assertThrows` | Page <= 0, SĐT `+84`/`0`, URL VietQR, `HttpServletRequest` mock | Chuẩn hóa đúng định dạng; ném `IllegalArgumentException` khi tham số sai | `PaginationUtilsTest` (18 test), `PhoneUtilTest`, `PageResultTest`, `SecretMaskUtilTest`, `TimeUtilTest`, `VietQrUrlTest`, `AuthPortalPolicyTest` |
| **TC-INT-01** | Kiểm thử tích hợp Mock H2 + JSON | Smoke Integration | Khởi tạo H2, đăng nhập BCrypt, tìm cơ sở, CRUD sản phẩm, kiểm tra hóa đơn/ghép kèo | Toàn bộ truy vấn JPA & Native SQL dịch T-SQL hoạt động không lỗi | `MockModeSmokeTest.verifyMockDatabaseAndCrudOperations` |

---

## 3. Nhóm UI E2E Test — Selenium POM + TestNG (`src/test/java/org/example/e2e/VSportHeadlessE2ETest.java`)

| Mã TC | Nhóm TestNG | Phụ thuộc / DataProvider | Page Object sử dụng | Các bước & Dữ liệu kiểm thử | Kết quả mong đợi & Ảnh bằng chứng |
|---|---|---|---|---|---|
| **TC-UI-01** | `smoke` | Độc lập | `LoginPage` | 1. Mở `GET /`<br>2. Đợi trang tải xong | Tiêu đề chứa `V-SPORT`, không có `HTTP Status 500` hay `ClassCastException` → `screenshots/01_landing_page.png` |
| **TC-UI-02** | `smoke` | `@DataProvider("invalidLoginData")` | `LoginPage` | 1. Mở `/?auth=login`<br>2. Nhập `(khach1@vsport.vn / sai_mat_khau_999)` và `(khongtontai@vsport.vn / 123456)`<br>3. Nhấn `Đăng nhập` | Hiện toast lỗi `#successToast.error` có nội dung thông báo lỗi; URL giữ ở trang đăng nhập → `screenshots/02_login_invalid_*.png` |
| **TC-UI-03** | `smoke` | `@DataProvider("validCustomerAccounts")` | `LoginPage` | 1. Mở `/?auth=login`<br>2. Đăng nhập lần lượt `khach2@vsport.vn / 123456` và `khach1@vsport.vn / 123456`<br>3. Đợi điều hướng | Điều hướng thành công khỏi `auth=login`, không lỗi 500 / `ClassCastException` → `screenshots/03_customer_logged_in_*.png` |
| **TC-UI-04** | `regression` | `dependsOnMethods = "test03_loginCustomerSuccess"` | `BasePage` / `LoginPage` | 1. Mở `/customer/dat-san`, `/customer/tai-khoan`, `/customer/gio-hang` bằng phiên `khach1` đã đăng nhập | Các trang tải HTTP 200, không lỗi SQL/500/404, hiển thị dữ liệu cơ sở mẫu (`V-SPORT` / `Quận 1`) → `screenshots/04_customer_booking_facilities.png`, `05_customer_account.png`, `06_customer_cart.png` |
| **TC-UI-05** | `regression` | Độc lập | `RegisterPage` | 1. Mở `/?auth=login`, chuyển tab **Đăng ký**<br>2. Nhập email sai định dạng, mật khẩu yếu, xác nhận không khớp, chưa tick điều khoản<br>3. Nhấn `Tạo tài khoản` | Hiển thị lỗi validation inline (`#regEmailError`, `#regPasswordError`, `#regConfirmPasswordError`, `#agreeTermsError`), không gửi request tạo rác → `screenshots/07_register_validation.png` |
| **TC-UI-06** | `regression` | Độc lập (tự đăng nhập `manager1@vsport.vn`) | `LoginPage`, `CrudPage` | 1. Đăng nhập `manager1@vsport.vn / 123456`<br>2. Mở `/manager/kho-dich-vu`<br>3. **Create:** Mở `#addModal`, tạo sản phẩm mới `E2E-SKU-...` / `"Nước uống E2E Selenium"`<br>4. **Read:** Tìm kiếm theo SKU vừa tạo, xác nhận hiển thị trong bảng<br>5. **Update:** Mở `#editModal`, đổi tên thành `"Nước uống E2E Updated"`, lưu và xác nhận<br>6. **Delete:** Nhấn xóa, xác nhận `#customConfirmSubmitBtn`, tìm lại xác nhận sản phẩm đã biến mất khỏi danh sách hoạt động | Hoàn tất trọn chu trình **CRUD (Create → Read → Update → Delete)** trên UI thực tế, không lỗi 500 → `screenshots/08_crud_created.png`, `09_crud_updated.png`, `10_crud_deleted.png` |

---

## 4. Tự động chụp ảnh lỗi (`ScreenshotListener`)
- Bất kỳ test TestNG nào thất bại (`ITestResult.FAILURE`) sẽ được `org.example.ui.listeners.ScreenshotListener.onTestFailure(...)` tự động chụp màn hình hiện tại lưu vào `screenshots/FAILED_<methodName>.png` và đính kèm vào gói Artifacts trên GitHub Actions.
