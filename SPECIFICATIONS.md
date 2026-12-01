# SPECIFICATIONS — Hệ thống Quản lý & Đặt sân Thể thao V-SPORT

- **Mã dự án / Học phần:** `SOF309_SD21308_TY00256_THKChau`
- **Tên hệ thống:** V-SPORT (`org.example:Backend_java`)
- **Nền tảng công nghệ:** Java 17, Jakarta Servlet 6.0 (Tomcat 10.1), JSP + JSTL 3.0, Hibernate ORM 6.4 / JPA 3.1, HikariCP 5.1, BCrypt, PayOS / VietQR (ZXing), H2 In-Memory + JSON Store (Mock Mode cho kiểm thử & CI).

---

## 1. Mục tiêu hệ thống

V-SPORT là ứng dụng web quản lý và đặt sân thể thao trực tuyến (Bóng đá, Cầu lông, Pickleball, Tennis, Bóng rổ, Bóng chuyền) cho phép:
1. **Khách hàng** tìm kiếm cơ sở, xem giá sân (giờ thường / giờ có đèn), đặt sân, gọi dịch vụ đi kèm, thanh toán qua VietQR/PayOS, hủy/yêu cầu hoàn tiền, ghép kèo và đánh giá sau khi chơi.
2. **Quản lý cơ sở (Manager)** quản lý sân, kho sản phẩm/dịch vụ (CRUD + tồn kho), khuyến mãi, mã QR định danh từng sân (`SanQR`), hóa đơn, hoàn tiền và ca làm việc nhân viên.
3. **Nhân viên lễ tân (Staff)** thực hiện check-in/check-out, tách hóa đơn dịch vụ, xử lý yêu cầu gọi đồ từ QR sân và ghi nhận thanh toán tại quầy.
4. **Quản trị viên (Admin)** quản trị toàn hệ thống, phê duyệt cơ sở/năng lực cơ sở (`CoSoCapability`), quản lý tài khoản và nhật ký kiểm toán (`AuditLog`).

---

## 2. Phân quyền vai trò (Roles)

| RoleID | Tên vai trò | Phạm vi & Quyền hạn chính | Tài khoản mẫu (Mock Mode, mật khẩu `123456`) |
|---|---|---|---|
| `1` | **Admin** | Quản trị hệ thống, duyệt cơ sở, quản lý tài khoản, thùng rác & audit log | `admin@vsport.vn` (`admin`) |
| `2` | **Quản lý (Manager)** | Quản lý sân, kho dịch vụ (`/manager/kho-dich-vu`), khuyến mãi, QR sân, hóa đơn, nhân sự theo `CoSoID` | `manager1@vsport.vn` (`manager1`), `manager2@vsport.vn` |
| `3` | **Khách hàng (Customer)** | Đặt sân (`/customer/dat-san`), giỏ hàng (`/customer/gio-hang`), tài khoản (`/customer/tai-khoan`), đánh giá, ghép kèo | `khach1@vsport.vn` (`khach1`), `khach2@vsport.vn` |
| `4` | **Lễ tân (Staff)** | Check-in/out sân, thu tiền, tách hóa đơn dịch vụ, xem ca làm việc | `staff1@vsport.vn` (`staff1`) |

---

## 3. Đặc tả các chức năng cốt lõi

### 3.1. Xác thực & Quản lý tài khoản (`/dangnhap`, `/dangky`, `/logout`, `/quen-mat-khau`)
- **Đăng nhập (`DangNhapServlet`):**
  - Hỗ trợ đăng nhập bằng **Email**, **Username** hoặc **Số điện thoại** (tự chuẩn hóa SĐT VN `0/+84/84`).
  - Hỗ trợ cả form truyền thống và AJAX (`X-Requested-With: XMLHttpRequest` trả JSON `{"success": true/false, ...}`).
  - **Chính sách bảo mật:**
    - Mật khẩu băm bằng BCrypt; chạy dummy BCrypt khi không tìm thấy tài khoản để chống timing attack.
    - Thông báo lỗi chung duy nhất `"Email, số điện thoại hoặc mật khẩu không chính xác."` cho mọi lỗi xác thực để không lộ tài khoản tồn tại.
    - Chặn open-redirect bằng `sanitizeRedirect()` (chỉ nhận đường dẫn nội bộ bắt đầu bằng `/` và không bắt đầu bằng `//`).
    - Giới hạn tần suất đăng nhập sai (`SimpleRateLimiter`: tối đa 5 lần/tài khoản, 20 lần/IP trong 5 phút).
    - Tự động hủy session cũ trước khi tạo session mới (`session fixation prevention`) và điều hướng đúng portal theo `RoleID`.
- **Đăng ký (`RegisterPage` / `/dangky`):**
  - Ràng buộc dữ liệu: Họ tên bắt buộc, SĐT hợp lệ, Email đúng định dạng, mật khẩu tối thiểu 8 ký tự gồm chữ hoa, chữ thường, số và ký tự đặc biệt (`Password1!`), xác nhận mật khẩu khớp và đồng ý điều khoản.
  - Ở chế độ Mock Mode (`vsport.mock.mode=true`), hệ thống chấp nhận mã OTP mặc định `123456` mà không cần gửi SMTP thật.

### 3.2. Đặt sân, Tính giá & Thanh toán (`/customer/dat-san`, `/customer/gio-hang`, `/customer/thanh-toan-qr`)
- Tính giá linh hoạt theo khung giờ thường (`GiaKhongDen`) và khung giờ lên đèn (`GiaCoDen`, mặc định từ `17:30`) qua `CourtPricingService`.
- Hỗ trợ giữ chỗ tạm (`SoftHold`), kiểm tra khung giờ check-in (`CheckInWindow`), xử lý No-Show (`NoShowEligibility`), hủy lịch & xem trước mức hoàn tiền (`CancellationPreview`, `RefundService`).
- Hỗ trợ tách hóa đơn dịch vụ riêng biệt (`ServiceBillSeparationService`, `CheckoutSplitBill`).

### 3.3. Quản lý Kho sản phẩm & Dịch vụ — CRUD (`/manager/kho-dich-vu`)
- Yêu cầu đăng nhập với `RoleID = 2` (Manager); trả HTTP `403 Forbidden` nếu sai vai trò, chuyển hướng `/dangnhap` nếu chưa đăng nhập.
- **Create (`action=add`):** Thêm mới sản phẩm/dịch vụ với SKU, tên sản phẩm, danh mục, đơn vị tính, giá nhập, giá bán, tồn kho, trạng thái.
- **Read (`GET /manager/kho-dich-vu`):** Liệt kê, tìm kiếm theo từ khóa (`search`), lọc theo danh mục (`category`) và trạng thái (`status`).
- **Update (`action=update`):** Chỉnh sửa thông tin sản phẩm/dịch vụ và cập nhật tồn kho (`action=nhap-kho`).
- **Delete (`action=delete`):** Xóa mềm (`IsDeleted = true`), có hộp thoại xác nhận (`#customConfirmModal`) và cho phép khôi phục tại Thùng rác.

### 3.4. Đánh giá sân (`DanhGiaService`) & Mã QR bảo mật theo sân (`SanQRService`)
- **Đánh giá:** Chỉ cho phép khách hàng đã hoàn thành lịch đặt sân đánh giá, số sao hợp lệ `1..5`, không cho phép bình luận rỗng hoặc đánh giá trùng cùng một lịch đặt sân.
- **Mã QR sân (`SanQR`):** Mỗi sân có 1 bản ghi QR duy nhất (`UUID v4` + `ShortCode` ngẫu nhiên, ràng buộc `UNIQUE`), chỉ Manager đúng `CoSoID` mới có quyền tạo/vô hiệu hóa/tạo lại (`regenerate`), mã cũ chuyển sang `REVOKED` trong `SanQRTokenHistory`, DTO công khai không lộ token/shortCode/coSoId/actor nội bộ.

---

## 4. Kiến trúc chế độ giả lập (Mock Mode — H2 + JSON)

Để đảm bảo kiểm thử cục bộ và CI/CD chạy độc lập, không phụ thuộc SQL Server hay máy chủ mail:
- Kích hoạt qua `-Dvsport.mock.mode=true` hoặc biến môi trường `VSPORT_MOCK_MODE=true` (`MockConfig`).
- `SqlServerCompatDataSource` + `SqlServerSqlTranslator` khởi tạo H2 In-Memory ở chế độ `MODE=MSSQLServer` và tự chuyển đổi các cú pháp T-SQL (`TOP`, `GETDATE`, `sys.columns`, `N'...'`).
- `MockSchemaInitializer` tự tạo toàn bộ 35+ bảng tương thích JPA/JDBC.
- `MockDataStore` nạp dữ liệu mẫu thực tế từ `mock-data/vsport-mock-data.json` (8 tài khoản kích hoạt sẵn, 3 cơ sở, danh sách sân, sản phẩm, lịch đặt sân, khuyến mãi).
- `LocalServerLauncher` khởi chạy Tomcat 10.1 nhúng cục bộ với parent-first `WebappLoader` tránh xung đột ClassLoader với Hibernate.
