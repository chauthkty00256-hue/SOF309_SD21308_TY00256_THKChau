# Nhật ký AI: Viết Unit Test cho Controller & Service bằng JUnit 5 + Mockito (Tuần 2 — Y3)

## 1. Ngữ cảnh & Mục tiêu
- **Dự án:** V-SPORT (Java 17, Jakarta Servlet 6.0, Hibernate 6.4, H2 + JSON Mock Mode).
- **Giai đoạn:** Tuần 2 (Y3 — Unit Test Controller/Service với JUnit 5 nâng cao).
- **Mục tiêu:** Viết bộ Unit Test chạy hoàn toàn tự động và ổn định bằng `mvn test` cho tầng Controller (`DangNhapServlet`, `DangKyServlet`, `KhoDichVuManagerServlet`, `QuanLySanServlet`, `ApDungKhuyenMaiServlet`, `QuanLyNguoiDungAdminServlet`) và các Service nghiệp vụ, bắt buộc áp dụng đầy đủ:
  - Mocking `HttpServletRequest` / `HttpServletResponse` / `HttpSession` bằng **Mockito**.
  - Kiểm thử tham số hóa **`@ParameterizedTest` + `@CsvSource` / `@ValueSource`** cho giá trị biên & phân vùng tương đương.
  - Kiểm thử ngoại lệ **`assertThrows()`**.
  - Kiểm thử giới hạn thời gian **`@Timeout`**.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> **Prompt 1 (Viết Controller Test cho `DangNhapServlet` dùng Mockito + `@CsvSource` + `assertThrows`):**
> "Đọc mã nguồn `DangNhapServlet.java` (doGet, doPost, xử lý AJAX JSON, chuẩn hóa SĐT VN, rate limiter, lọc open-redirect). Hãy viết bộ Unit Test JUnit 5 tại `src/test/java/org/example/controllers/DangNhapServletTest.java` dùng Mockito giả lập `HttpServletRequest`/`HttpServletResponse`/`HttpSession`, bắt buộc có `@ParameterizedTest` + `@CsvSource`, `assertThrows()`, `@Timeout`, gắn mã `TC_AUTH_*` vào `@DisplayName` và chạy độc lập trên H2 Mock Mode."

> **Prompt 2 (Mở rộng bộ Controller Test theo các mã TC trong `docs/TEST_CASES.md`):**
> "Tiếp tục viết các lớp Controller Test cho `DangKyServlet`, `KhoDichVuManagerServlet`, `QuanLySanServlet`, `ApDungKhuyenMaiServlet` và `QuanLyNguoiDungAdminServlet` trong `src/test/java/org/example/controller/`, cô lập dữ liệu H2 Mock sang thư mục tạm để không làm bẩn `mock-data/vsport-mock-data.json`, có `@Timeout(5s)` và đối chiếu đúng mã `TC_*`."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Trong `DangNhapServletTest.java` (bản AI sinh ban đầu):**
  - AI tạo lớp test đặt trong package `org.example.controllers`, gọi trực tiếp `servlet.doPost(req, resp)` và `servlet.doGet(req, resp)`.
  - AI gán cố định `when(req.getRemoteAddr()).thenReturn("127.0.0.1")` cho mọi dòng `@CsvSource`.
  - AI dùng `assertThrows(NullPointerException.class, ...)` khi gọi `servlet.service(null, resp)`.
- **Trong các lớp `org.example.controller.*ControllerTest`:**
  - AI tạo `MockTestEnvironment` để bật `-Dvsport.mock.mode=true` và khởi tạo H2 Mock DB chung với file `mock-data/vsport-mock-data.json` gốc.
  - AI sinh đầy đủ các `@ParameterizedTest` với `@CsvSource` cho đăng nhập 4 vai trò, đăng ký/OTP, CRUD Kho dịch vụ, áp dụng mã khuyến mãi và phân quyền Admin/Manager.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Những điểm AI làm sai hoặc thiếu & cách đã tự chỉnh sửa:**
  1. **Lỗi truy cập `protected doGet/doPost` khác package:** Lớp test `DangNhapServletTest` đặt ở package `org.example.controllers` trong khi `DangNhapServlet` ở `org.example.controller`, nên gọi trực tiếp `doPost()` gây lỗi biên dịch. → **Sửa:** Chuyển sang gọi `servlet.service(req, resp)` kèm `when(req.getMethod()).thenReturn("POST" / "GET")`, vừa đúng chuẩn `HttpServlet` vừa không phải phá vỡ encapsulation của mã nguồn chính.
  2. **Lỗi nhiễu chéo do `SimpleRateLimiter.SHARED`:** `DangNhapServlet` giới hạn 5 lần/tài khoản và 20 lần/IP; khi tất cả dòng `@CsvSource` dùng chung IP `127.0.0.1`, các ca chạy sau bị chặn rate-limit sai lệch. → **Sửa:** Bổ sung bộ sinh IP tăng dần `nextTestIp()` (`127.0.1.x`) bằng `AtomicInteger` để mỗi lần chạy độc lập hoàn toàn.
  3. **Sai loại ngoại lệ khi gọi `servlet.service(null, resp)`:** `HttpServlet.service()` ném `jakarta.servlet.ServletException` (không phải `NullPointerException`). → **Sửa:** Đổi assertion sang `assertThrows(jakarta.servlet.ServletException.class, ...)`.
  4. **Tránh ghi đè `mock-data/vsport-mock-data.json` gốc khi chạy Unit Test:** Cấu hình `MockTestEnvironment.initIsolatedMockDb()` sao chép JSON ra file tạm trong `target/test-mock-data/` trước khi chạy test.
  5. **Bổ sung `@Timeout` và gắn mã `TC_*` vào `@DisplayName`:** Thêm `@Timeout(value = 5, unit = TimeUnit.SECONDS)` cho toàn bộ controller test và gắn rõ mã `TC_AUTH_01..09`, `TC_REG_*`, `TC_PROMO_*`, `TC_MGR_*`, `TC_ADM_*` để truy vết trực tiếp với `docs/TEST_CASES.md`.
- **Kết quả kiểm chứng thực tế:**
  - Chạy `mvn test` đạt **100% Pass (`0 Failures, 0 Errors, 0 Skipped`) — `BUILD SUCCESS`**, gồm:
    - `org.example.controllers.DangNhapServletTest` (20 lượt chạy: `@ParameterizedTest` + `@CsvSource`, `assertThrows`, `@Timeout`).
    - Nhóm `org.example.controller.*` (`DangNhapControllerTest`, `DangKyControllerTest`, `KhoDichVuManagerControllerTest`, `QuanLySanAndKhuyenMaiControllerTest`, `ApDungKhuyenMaiControllerTest`, `QuanLyNguoiDungAdminControllerTest`).
    - Các lớp Service & Utility Unit Test (`DanhGiaServiceTest`, `CourtPricingServiceTest`, `CheckoutSplitBillTest`, `PhoneUtilTest`, `SanQRServiceSmokeTest`, `MockModeSmokeTest`, ...).
