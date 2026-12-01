# Nhật Ký AI — Thiết Kế & Sinh Unit Test (Tuần 2 — Y2)

- **Giai đoạn:** Tuần 2 (Unit Test Controller & Service với JUnit 5, Mockito, `@ParameterizedTest`, `@CsvSource`, `assertThrows()`)
- **Mục tiêu:** Thiết kế bộ ca kiểm thử cho tầng Controller (`DangNhapServlet`) và rà soát toàn bộ bộ Unit Test của dự án V-SPORT chạy ổn định bằng `mvn test` trên môi trường giả lập H2 + JSON.

---

## 1. Prompt đã sử dụng với AI

> **Prompt 1 (Phân tích Servlet & thiết kế bảng ca kiểm thử):**
> "Đọc mã nguồn `DangNhapServlet.java` (doGet, doPost, xử lý AJAX JSON, chuẩn hóa SĐT VN, rate limiter, lọc open-redirect). Hãy đề xuất bộ Unit Test JUnit 5 đặt trong `src/test/java/org/example/controllers/DangNhapServletTest.java` dùng Mockito cho `HttpServletRequest`/`HttpServletResponse`/`HttpSession`, bắt buộc có `@ParameterizedTest` + `@CsvSource` và `assertThrows()`, chạy độc lập trên H2 Mock Mode."

> **Prompt 2 (Rà soát toàn bộ Unit Test hiện có):**
> "Quét toàn bộ thư mục `src/test/java` để liệt kê các test hiện có sử dụng `@ParameterizedTest`, `assertThrows()`, Mockito và xác định các lỗi làm `mvn test` bị treo hoặc fail."

---

## 2. Kết quả AI đề xuất & Phần đã rà soát / chỉnh sửa lại

### 2.1. Thiết kế `DangNhapServletTest` (`src/test/java/org/example/controllers/DangNhapServletTest.java`)
- **AI đề xuất ban đầu:** Tạo test gọi trực tiếp `servlet.doPost(req, resp)` với IP cố định `127.0.0.1` cho tất cả các dòng `@CsvSource`.
- **Điểm đã phát hiện và tự chỉnh sửa:**
  1. `doGet` và `doPost` có phạm vi `protected` trong `org.example.controller`, trong khi lớp test đặt ở package `org.example.controllers` (theo đúng yêu cầu nghiệm thu) → chuyển sang gọi `servlet.service(req, resp)` kèm `when(req.getMethod()).thenReturn("POST" / "GET")` để vừa gọi đúng cơ chế chuẩn của `HttpServlet` vừa giữ nguyên encapsulation của mã nguồn chính.
  2. `DangNhapServlet` áp dụng `SimpleRateLimiter.SHARED` theo cả tài khoản và IP (`LOGIN_ID_MAX_ATTEMPTS = 5`, `LOGIN_IP_MAX_ATTEMPTS = 20`) → bổ sung bộ sinh IP tăng dần `nextTestIp()` (`127.0.1.x`) để các dòng `@CsvSource` không ảnh hưởng lẫn nhau.
  3. Bổ sung thêm ca kiểm thử bảo mật Open-Redirect (`//evil.example.com`, `https://evil.example.com/phish`) bằng `@CsvSource` và kiểm thử `assertThrows(NullPointerException.class, ...)` khi `req` hoặc `resp` là `null`.

### 2.2. Thống kê các kỹ thuật JUnit 5 đạt chuẩn trong dự án
- **`src/test/java/org/example/controllers/DangNhapServletTest.java`:**
  - `doPost_ajaxLoginParameterized`: `@ParameterizedTest` + `@CsvSource` (9 bộ dữ liệu cho 4 vai trò Admin/Manager/Customer/Staff + sai mật khẩu + tài khoản không tồn tại + rỗng).
  - `doPost_phoneLoginParameterized`: `@ParameterizedTest` + `@CsvSource` (5 bộ dữ liệu cho SĐT `0...`, `+84...`, sai mật khẩu, sai định dạng).
  - `doGet_sanitizesRedirectUrl`: `@ParameterizedTest` + `@CsvSource` (4 bộ dữ liệu kiểm tra chống Open-Redirect).
  - `doGetAndDoPost_nullRequestThrowsException`: kiểm thử ngoại lệ bằng `assertThrows()`.
- **Các lớp Service & Utility Unit Test khác:**
  - `DanhGiaServiceTest`: `@ParameterizedTest` + `@ValueSource(ints = {0, -1, 6, 100})`.
  - `assertThrows()` được dùng rộng rãi trong 7 file test (`DangNhapServletTest`, `CourtPricingServiceTest`, `CheckoutSplitBillTest`, `PhoneUtilTest`, `PayOSConfigChallengeTest`, `PasswordResetChallengeTest`, `PageResultTest`).

---

## 3. Kết quả thực thi `mvn test`
- Chạy trên môi trường H2 + JSON Mock Mode (`-Dvsport.mock.mode=true`):
  - Toàn bộ Unit Test (Controller + Service + Utility + Mock Integration) biên dịch sạch và đạt `BUILD SUCCESS` (`0 Failures, 0 Errors`).
  - Kết quả chi tiết lưu tại `target/surefire-reports/TEST-org.example.controllers.DangNhapServletTest.xml` và các file `TEST-*.xml` khác.
