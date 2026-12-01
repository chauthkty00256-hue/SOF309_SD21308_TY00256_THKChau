# Nhật ký AI: Dùng AI + RAG Thiết Kế Test Plan & Bộ Test Cases (Tuần 1 — Y2)

## 1. Ngữ cảnh & Mục tiêu
- **Dự án:** V-SPORT — Hệ thống Quản lý & Đặt sân Thể thao Trực tuyến (Java 17, Jakarta Servlet 6.0, JSP/JSTL, Hibernate 6.4, H2 Mock Mode + `mock-data/vsport-mock-data.json`).
- **Giai đoạn:** Tuần 1 (Y2 — Phân tích đặc tả nghiệp vụ và sinh tài liệu kiểm thử).
- **Mục tiêu:** Cung cấp toàn bộ đặc tả `docs/SPECIFICATIONS.md`, dữ liệu mẫu `mock-data/vsport-mock-data.json` và cấu trúc Servlet/Service trong `src/main/` cho AI (mô hình RAG theo ngữ cảnh mã nguồn) để sinh:
  - Kế hoạch kiểm thử chi tiết `docs/TEST_PLAN.md`.
  - Bộ kịch bản kiểm thử chuẩn hóa `docs/TEST_CASES.md` áp dụng **Phân vùng tương đương (EP)**, **Phân tích giá trị biên (BVA)**, **Đoán lỗi (EG)**, **Chuyển trạng thái (ST)** và **Kiểm thử bảo mật/phân quyền (SEC)**.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> **Prompt 1 (Sinh Test Plan theo đặc tả thực tế của V-SPORT):**
> "Bạn là QA Lead. Dựa vào toàn bộ đặc tả nghiệp vụ trong `docs/SPECIFICATIONS.md` và dữ liệu mẫu trong `mock-data/vsport-mock-data.json` của hệ thống V-SPORT (4 vai trò: Admin, Manager, Customer, Staff; chạy H2 Mock Mode với Embedded Tomcat 10.1), hãy viết tài liệu `docs/TEST_PLAN.md` đầy đủ: Mục tiêu, Phạm vi In-Scope/Out-of-Scope, Chiến lược kiểm thử (EP/BVA/Negative/UI POM/RBAC), Entry/Exit Criteria, Môi trường Local vs CI/CD và Bảng quản lý rủi ro bám sát mã nguồn thực tế."

> **Prompt 2 (Sinh ma trận Test Cases truy vết ngược mã BR/NFR):**
> "Từ `docs/SPECIFICATIONS.md` và `docs/TEST_PLAN.md`, hãy thiết kế bộ kịch bản kiểm thử chi tiết `docs/TEST_CASES.md` cho toàn bộ các phân hệ: Đăng nhập/Phân quyền, Đăng ký/OTP/Quên mật khẩu, Tài khoản/Hồ sơ, Tìm kiếm/Bản đồ/Khuyến mãi, Đặt sân/Giỏ hàng/Hủy & Hoàn tiền, CRUD Manager (Kho dịch vụ, Sân, Khuyến mãi), Staff Check-in và Admin. Mỗi ca phải có Test Case ID, kỹ thuật (`EP`, `BVA`, `EG`, `SEC`, `ST`), tầng thực thi (`Unit`, `Integ`, `UI`, `Manual`), dữ liệu lấy trực tiếp từ `vsport-mock-data.json` và đối chiếu đúng thông báo thực tế từ Servlet."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Với `docs/TEST_PLAN.md`:** AI đề xuất cấu trúc 7 phần chuẩn IEEE 829 gồm chiến lược EP/BVA cho các trường số/chuỗi, bảng môi trường Local/CI và danh sách tài khoản mẫu. Tuy nhiên bản nháp đầu của AI giả định:
  - Cơ sở dữ liệu chạy trên MySQL/SQL Server thật trong CI.
  - Quá trình đăng ký gửi email OTP qua SMTP thật.
  - Mọi phân quyền đều đi qua 1 `AuthFilter` tập trung.
- **Với `docs/TEST_CASES.md`:** AI sinh khung ~75 test cases chia theo 6 nhóm chức năng với các giá trị biên phổ biến (`password < 8`, `donGia <= 0`, `soSao` ngoài `[1..5]`, `gioKetThuc <= gioBatDau`). Tuy nhiên:
  - Một số URL bị đoán sai so với Servlet thật (AI viết `/login`, `/register`, `/products` thay vì `/?auth=login`, `/dangnhap`, `/dangky`, `/manager/kho-dich-vu`, `/customer/dat-san`).
  - Dữ liệu mẫu dùng email giả định (`user1@gmail.com`) thay vì dữ liệu thật trong `mock-data/vsport-mock-data.json` (`admin`, `manager1@vsport.vn`, `khach1@vsport.vn`, `staff1`, `VSPORT10`, `WELCOME20`).
  - Chưa chỉ ra các rủi ro/bất đồng bộ thực tế tồn tại trong `src/main/`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Những điểm AI làm sai hoặc thiếu đã được tự kiểm tra lại từ `src/main/` và chỉnh sửa:**
  1. **Sửa toàn bộ Endpoint & Selector thực tế:** Đối chiếu trực tiếp từng `@WebServlet` (`DangNhapServlet` → `/dangnhap`, `DatSanServlet` → `/customer/dat-san`, `KhoDichVuManagerServlet` → `/manager/kho-dich-vu`, `ApDungKhuyenMaiServlet` → `/api/promotion/apply`) để test case khớp 100% với ứng dụng.
  2. **Chuẩn hóa dữ liệu nền theo `mock-data/vsport-mock-data.json`:** Thay toàn bộ dữ liệu giả định bằng dữ liệu thật (6 tài khoản mẫu mật khẩu `123456`, Mock OTP `123456`, 3 cơ sở, 10 sản phẩm/dịch vụ, 3 mã khuyến mãi `VSPORT10`, `PICKLE50K`, `WELCOME20`, 6 đơn đặt sân mẫu).
  3. **Bổ sung bảng Rủi ro thực tế (`R-01` đến `R-05`) vào `TEST_PLAN.md`:** Ghi nhận cụ thể việc `MockDataStore` tự ghi ngược file JSON sau 800ms (`R-01`), `SimpleRateLimiter.SHARED` giữ trạng thái trong RAM (`R-02`), các điểm lệch UI/Backend như `?auth=register`, `giaNhap = 0` ở dịch vụ thuê (`R-03`), phụ thuộc PayOS/SMTP ngoài (`R-04`) và phân quyền rải ở Servlet (`R-05`).
  4. **Mở rộng và gắn truy vết BR/NFR lên 91 Test Cases trong `docs/TEST_CASES.md`:** Bổ sung đầy đủ các ca bảo mật Open-Redirect (`TC_AUTH_09`), cô lập chi nhánh `CoSoID=1` vs `CoSoID=2` (`TC_AUTH_13`), rate limit 5 lần/5 phút (`TC_AUTH_08`), chuẩn hóa SĐT VN `0`/`+84` (`TC_AUTH_03`, `TC_AUTH_06`) và phân rõ trạng thái thực thi từng tầng (`Unit`, `UI`, `Manual`).
