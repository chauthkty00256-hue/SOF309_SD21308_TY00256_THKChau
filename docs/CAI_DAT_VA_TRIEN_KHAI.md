# HƯỚNG DẪN CÀI ĐẶT, CHẠY LOCAL & KIỂM THỬ TỰ ĐỘNG — V-SPORT

Tài liệu này hướng dẫn nhanh cách biên dịch, khởi chạy ứng dụng **V-SPORT** trên máy cục bộ và chạy trọn bộ kiểm thử tự động (JUnit 5 + Selenium POM + TestNG) mà **không cần cài đặt SQL Server hay SMTP thật** nhờ chế độ **H2 + JSON Mock Mode**.

---

## 1. Yêu cầu môi trường

| Thành phần | Phiên bản khuyến nghị | Ghi chú |
| :--- | :--- | :--- |
| **JDK** | JDK 17 (Temurin / OpenJDK) | Dự án cấu hình `<maven.compiler.source>17</maven.compiler.source>` |
| **Apache Maven** | 3.8+ | Dùng để build `.war` và chạy kiểm thử Surefire |
| **Google Chrome** | Bản ổn định mới nhất | Cần cho bộ kiểm thử giao diện Selenium 4 (Selenium Manager tự tải ChromeDriver tương thích) |
| **Tomcat (tùy chọn)** | Tomcat 10.1 hoặc Tomcat 11 (Jakarta EE 10+) | Đã tích hợp sẵn **Embedded Tomcat 10.1.31** trong `LocalServerLauncher` và đã kiểm chứng chạy mượt trên **Smart Tomcat 11.0.27** (`http://localhost:8080/Backend_java`) |
| **SQL Server (tùy chọn)** | SQL Server 2019+ | Mặc định toàn bộ chạy web & kiểm thử dùng **H2 In-Memory Mock Mode** (`MockSchemaInitializer` tự dựng schema + `mock-data/vsport-mock-data.json`), không cần cài SQL Server |

---

## 2. Chế độ H2 + JSON Mock Mode (Mặc định cho Kiểm thử & Demo)

- Khi truyền `-Dvsport.mock.mode=true` (đã bật sẵn trong `pom.xml` và `.github/workflows/test.yml`), ứng dụng tự động:
  1. Khởi tạo cơ sở dữ liệu **H2 In-Memory** ở chế độ tương thích SQL Server (`MODE=MSSQLServer`) thông qua `MockSchemaInitializer` và `SqlServerSqlTranslator`.
  2. Nạp dữ liệu mẫu từ `mock-data/vsport-mock-data.json` (3 cơ sở, 9 sân, 10 sản phẩm/dịch vụ, 3 mã khuyến mãi, 6 đơn đặt sân và 6 tài khoản mẫu).
  3. Dùng **Mock OTP cố định `123456`** thay cho gửi email SMTP thật.

### Danh sách tài khoản mẫu (Mật khẩu chung: `123456`)

| Vai trò (`RoleID`) | Username | Email | SĐT | Cơ sở quản lý |
| :--- | :--- | :--- | :--- | :--- |
| **Admin (1)** | `admin` | `admin@vsport.vn` | `0901000001` | Toàn hệ thống |
| **Manager (2)** | `manager1` | `manager1@vsport.vn` | `0901000002` | Cơ sở 1 (Quận 1) & Cơ sở 3 |
| **Manager (2)** | `manager2` | `manager2@vsport.vn` | `0901000005` | Cơ sở 2 (Thủ Đức) |
| **Customer (3)** | `khach1` | `khach1@vsport.vn` | `0901000003` | Khách hàng (96 điểm uy tín) |
| **Customer (3)** | `khach2` | `khach2@vsport.vn` | `0901000006` | Khách hàng (88 điểm uy tín) |
| **Staff (4)** | `staff1` | `staff1@vsport.vn` | `0901000004` | Lễ tân Cơ sở 1 |

---

## 3. Khởi chạy Web cục bộ (`http://localhost:8080`)

### Cách 1: Chạy nhanh bằng Embedded Tomcat (khuyên dùng)
1. Mở dự án bằng IntelliJ IDEA hoặc VS Code.
2. Chạy phương thức `main()` trong lớp `src/test/java/org/example/mock/LocalServerLauncher.java` (mặc định bật Mock Mode trên cổng `8080`).
3. Truy cập `http://localhost:8080/` và đăng nhập bằng các tài khoản mẫu ở mục 2.

### Cách 2: Chạy bằng Smart Tomcat (Tomcat 10.1 / 11) hoặc đóng gói `.war`
```bash
mvn clean package -DskipTests
```
- Với **Smart Tomcat (IntelliJ IDEA)**: chạy cấu hình Tomcat 10.1 / 11 với context `/Backend_java`, ứng dụng tự bật **H2 + JSON Mock Mode** và truy cập tại `http://localhost:8080/Backend_java`.
- Với **Tomcat rời**: copy `target/Backend_java-1.0-SNAPSHOT.war` vào thư mục `webapps/` của Tomcat 10.1 / 11.

---

## 4. Chạy bộ kiểm thử tự động

### 4.1. Unit Test, Controller Test & Mock Integration Test (JUnit 5 — Profile mặc định `unit-junit5`)
```bash
mvn test
```
- Chạy riêng 1 lớp Controller Test:
```bash
mvn test -Dtest=*ControllerTest
mvn test -Dtest=DangNhapServletControllerTest
```
- Báo cáo JUnit XML được lưu tại `target/surefire-reports/`.

### 4.2. Automation UI Test — Selenium POM + TestNG (Profile `e2e-testng`)
Bộ E2E tự động bật Embedded Tomcat trên cổng riêng (mặc định `18080`), mở Chrome, chạy các kịch bản theo `testng.xml` và tự tắt server sau khi hoàn tất:

```bash
# Chạy đầy đủ Smoke + Regression ở chế độ Chrome Headless (giống CI)
mvn test -Pe2e-testng

# Chỉ chạy nhóm smoke (Trang chủ + Đăng nhập)
mvn test -Pe2e-testng -Dgroups=smoke

# Chạy mở cửa sổ Chrome thật để demo trực quan trước giảng viên
mvn test -Pe2e-testng -Dheadless=false
```

- Báo cáo HTML/XML của TestNG nằm tại `target/surefire-reports/emailable-report.html` và `target/surefire-reports/testng-results.xml`.
- Ảnh chụp các bước kiểm thử và ảnh tự động khi test lỗi (`FAILED_*.png`) được lưu trong thư mục `screenshots/`.

---

## 5. Lưu ý khôi phục dữ liệu mẫu
Trong quá trình chạy ứng dụng thủ công, `MockDataStore` có thể ghi thay đổi trở lại `mock-data/vsport-mock-data.json`. Để đưa dữ liệu mẫu về trạng thái sạch ban đầu:
```bash
git checkout -- mock-data/vsport-mock-data.json
```
