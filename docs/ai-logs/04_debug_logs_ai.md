# Nhật ký AI: Phân Tích Stack Trace & Debug Lỗi Kiểm Thử (Tuần 5 — Y6)

## 1. Ngữ cảnh & Mục tiêu
- **Dự án:** V-SPORT (Java 17 / Jakarta EE / Hibernate 6 / Tomcat 10.1 nhúng / H2 + JSON Mock Mode).
- **Mục tiêu:** Đưa các stack trace lỗi thực tế phát sinh khi biên dịch, chạy Unit Test (`mvn test`) và chạy Selenium Chrome Headless (`mvn test -Pe2e-testng`) cho AI phân tích nguyên nhân gốc rễ, sau đó tự kiểm chứng và sửa triệt để trước khi chạy CI/CD trên GitHub Actions *(chi tiết cấu hình CI/CD được ghi riêng tại `docs/ai-logs/05_github_actions_ai.md`)*.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> **Prompt tiêu biểu:**
> "Dưới đây là các stack trace thực tế khi chạy Embedded Tomcat (`LocalServerLauncher`), `mvn test` (JUnit 5 + Mockito trên H2 Mock) và `mvn test -Pe2e-testng` (Selenium Chrome Headless): `[dán stack trace ClassCastException, JdbcSQLSyntaxErrorException, cảnh báo byte-buddy-agent, lỗi RunMigrationTest, AssertionFailedError và xung đột Surefire Provider]`. Hãy phân tích nguyên nhân gốc rễ từng lỗi theo mã nguồn thực tế và đề xuất hướng sửa an toàn không làm ảnh hưởng dữ liệu chính."

---

## 3. Phân tích Stack Trace từ AI & Chỉnh sửa đã áp dụng của Sinh viên

### Lỗi 1: `ClassCastException` giữa 2 ClassLoader khi đăng nhập trên Tomcat nhúng (`LocalServerLauncher`)

#### Stack trace tiêu biểu
```text
2026-11-26 22:27:03 [http-nio-8080-exec-4] ERROR org.example.dao.impl.TaiKhoanDAOImpl - Lỗi đăng nhập khách hàng khach1:
java.lang.ClassCastException: class org.example.model.TaiKhoan cannot be cast to class org.example.model.TaiKhoan
  (org.example.model.TaiKhoan is in unnamed module of loader 'app';
   org.example.model.TaiKhoan is in unnamed module of loader org.apache.catalina.loader.ParallelWebappClassLoader @683dbc2c)
	at org.example.dao.impl.TaiKhoanDAOImpl.dangNhapKhachHang(TaiKhoanDAOImpl.java:355) ~[classes/:?]
	at org.example.controller.DangNhapServlet.doPost(DangNhapServlet.java:230) ~[classes/:?]
	at jakarta.servlet.http.HttpServlet.service(HttpServlet.java:547) ~[jakarta.servlet-api-6.0.0.jar:6.0.0]
```

#### Nguyên nhân gốc rễ
- `LocalServerLauncher` chạy với `target/classes` nằm trên system classpath (`app` classloader) đồng thời mount `DirResourceSet("/WEB-INF/classes", target/classes)` vào Tomcat `Context`.
- Mặc định `ParallelWebappClassLoader` hoạt động theo cơ chế **child-first** (`delegate = false`), nên Servlet/DAO nạp một bản `org.example.model.TaiKhoan` từ `ParallelWebappClassLoader`, trong khi Hibernate/JPA lại trả về đối tượng `TaiKhoan` được nạp từ `app` classloader -> JVM ném `ClassCastException` khi ép kiểu cùng tên lớp nhưng khác classloader.

#### Hướng xử lý đã áp dụng
- Cập nhật `src/test/java/org/example/mock/LocalServerLauncher.java`:
  - Gắn `ctx.setParentClassLoader(LocalServerLauncher.class.getClassLoader())` và bật `WebappLoader.setDelegate(true)` (parent-first delegation) trong khi vẫn giữ `DirResourceSet` để Tomcat quét đầy đủ annotation `@WebServlet`, `@WebFilter`, `@WebListener`.
  - Tách API `LocalServerLauncher.start(int port)` và `LocalServerLauncher.stop(Tomcat)` để tái sử dụng trực tiếp trong suite Selenium/TestNG E2E.

---

### Lỗi 2: `JdbcSQLSyntaxErrorException` do sai lệch Schema H2 Mock so với Entity JPA & Native SQL

#### Stack trace tiêu biểu

**(2a) Thiếu cột `RequiresRefundReview` trên bảng `LichDatSan` (`MockModeSmokeTest`):**
```text
ERROR org.hibernate.engine.jdbc.spi.SqlExceptionHelper - Column "DS1_0.REQUIRESREFUNDREVIEW" not found; SQL statement:
select hd1_0.HoaDonID, ..., ds1_0.RequiresRefundReview, ... from HoaDon hd1_0 join LichDatSan ds1_0 ...
Caused by: org.h2.jdbc.JdbcSQLSyntaxErrorException: Column "DS1_0.REQUIRESREFUNDREVIEW" not found [42122-224]
	at org.example.dao.impl.HoaDonDAOImpl.getRecentInvoicesByCoSo(HoaDonDAOImpl.java:204)
	at org.example.mock.MockModeSmokeTest.verifyMockDatabaseAndCrudOperations(MockModeSmokeTest.java:113)
```

**(2b) Sai tên cột `TrangThai` trên bảng `SanQRTokenHistory` và thiếu ràng buộc `UNIQUE` trên bảng `SanQR` (gây 23 Failures + 6 Errors trên `SanQRManagerFeatureTest` & `SanQRServiceSmokeTest`):**
```text
ERROR org.example.service.manager.SanQRService - Lỗi getOrCreate SanQR sanId=10: could not prepare statement
[Column "TRANGTHAI" not found; SQL statement:
insert into SanQRTokenHistory (IssuedAt,RevokeReason,RevokedAt,RevokedBy,SanID,SanQRID,ShortCode,TokenHash,TrangThai,HistoryID) values (?,?,?,?,?,?,?,?,?,default) [42122-224]]
Caused by: org.h2.jdbc.JdbcSQLSyntaxErrorException: Column "TRANGTHAI" not found
	at org.h2.message.DbException.getJdbcSQLException(DbException.java:514)
```

**(2c) Sai tên cột khóa chính `ChiTietKeoID` trên bảng `ChiTietGhepKeo` (phát hiện từ log Tomcat khi chạy Selenium E2E):**
```text
org.h2.jdbc.JdbcSQLSyntaxErrorException: Column "CT.CHITIETKEOID" not found; SQL statement: ...
	at org.h2.expression.ExpressionColumn.getColumnException(ExpressionColumn.java:244)
```

#### Nguyên nhân gốc rễ
- `MockSchemaInitializer` khởi tạo bảng H2 bằng DDL thủ công, trong đó một số bảng còn thiếu/lệch tên cột so với Entity JPA mới nhất (`Lichdatsan.requiresRefundReview`, `SanQRTokenHistory.trangThai`, `ChiTietGhepKeo.ChiTietKeoID`) và thiếu constraint `UQ_SanQR_SanID`, `UQ_SanQR_Token`, `UQ_SanQR_ShortCode`.

#### Hướng xử lý đã áp dụng
- Cập nhật `src/main/java/org/example/mock/MockSchemaInitializer.java`:
  - Bổ sung `RequiresRefundReview BOOLEAN DEFAULT FALSE` vào bảng `LichDatSan`.
  - Đổi cột `Status` -> `TrangThai` trong bảng `SanQRTokenHistory`.
  - Bổ sung `CONSTRAINT UQ_SanQR_SanID UNIQUE (SanID)`, `CONSTRAINT UQ_SanQR_Token UNIQUE (Token)`, `CONSTRAINT UQ_SanQR_ShortCode UNIQUE (ShortCode)` vào bảng `SanQR`.
  - Đổi cột `ChiTietID` -> `ChiTietKeoID` trong bảng `ChiTietGhepKeo`.

---

### Lỗi 3: Mockito `byte-buddy-agent` tự attach động gây treo tiến trình (hang) / cảnh báo trên JDK 21

#### Log tiêu biểu
```text
[INFO] Running org.example.service.billing.ServiceBillSeparationServiceTest
WARNING: A Java agent has been loaded dynamically (C:\Users\ASUS\.m2\repository\net\bytebuddy\byte-buddy-agent\1.14.12\byte-buddy-agent-1.14.12.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: Dynamic loading of agents will be disallowed by default in a future release
(Tiến trình bị treo > 120s không trả về)
```

#### Nguyên nhân gốc rễ
- Từ JDK 21+, cơ chế self-attach động của Mockito (`byte-buddy-agent`) bị cảnh báo và có thể bị chặn/treo trên môi trường sandbox hoặc container CI nếu không khai báo `-javaagent` ngay khi khởi động JVM.

#### Hướng xử lý đã áp dụng
- Cấu hình `<argLine>` trong `maven-surefire-plugin` của `pom.xml`:
  ```xml
  <argLine>-XX:+IgnoreUnrecognizedVMOptions -XX:+EnableDynamicAgentLoading -javaagent:${settings.localRepository}/net/bytebuddy/byte-buddy-agent/1.14.12/byte-buddy-agent-1.14.12.jar</argLine>
  ```
- Bổ sung `-XX:+IgnoreUnrecognizedVMOptions` để tương thích tuyệt đối với cả JDK 17 (trên GitHub Actions `ubuntu-latest`) và JDK 21 (máy cục bộ).

---

### Lỗi 4: Các script tiện ích Migration / DB Admin ở `org.example.*Test` chạy ngoài ý muốn trong `mvn test`

#### Stack trace tiêu biểu
```text
[ERROR] org.example.RunMigrationTest.runMigrationAndVerify <<< ERROR!
java.nio.file.NoSuchFileException: sql\migration_payos_payment_attempt.sql
	at org.example.RunMigrationTest.runMigrationAndVerify(RunMigrationTest.java:25)

[ERROR] org.example.ResetSessionStateTest.resetSession <<< ERROR!
org.h2.jdbc.JdbcSQLSyntaxErrorException: Column "TRANGTHAI" not found; SQL statement:
UPDATE HoaDon SET TrangThai = 'Chờ thanh toán', PhieuGiamGiaID = NULL WHERE DatSanID = ?; [42122-224]

[ERROR] org.example.ResetTestPasswordTest.resetPassword <<< FAILURE!
org.opentest4j.AssertionFailedError: Should update at least one staff account ==> expected: <true> but was: <false>
```

#### Nguyên nhân gốc rễ
- 11 lớp tiện ích chạy tay với SQL Server thật (`RunMigrationTest`, `RunSanQRMigrationTest`, `ResetSessionStateTest`, `ResetTestPasswordTest`,...) được đặt tên hậu tố `*Test.java` ngay dưới root package `org.example`, khiến Surefire tự động nhặt vào pha kiểm thử CI dù các file `sql/*.sql` không tồn tại và đây không phải unit test.

#### Hướng xử lý đã áp dụng
- Cấu hình `<excludes>` trong profile mặc định `unit-junit5` của `pom.xml`:
  ```xml
  <excludes>
      <exclude>org/example/*Test.java</exclude>
      <exclude>org/example/e2e/**</exclude>
  </excludes>
  ```

---

### Lỗi 5: `AssertionFailedError` trong `SanQRServiceSmokeTest.test19_resolveDtoDoesNotLeakInternalFields`

#### Stack trace tiêu biểu
```text
[ERROR] org.example.service.manager.SanQRServiceSmokeTest.test19_resolveDtoDoesNotLeakInternalFields <<< FAILURE!
org.opentest4j.AssertionFailedError: DTO không được lộ ID nội bộ: sanId ==> expected: <false> but was: <true>
	at org.example.service.manager.SanQRServiceSmokeTest.test19_resolveDtoDoesNotLeakInternalFields(SanQRServiceSmokeTest.java:328)
```

#### Nguyên nhân gốc rễ
- Trước đây `SanQRResolveDTO` không chứa `sanId`. Ở task QR-03A sau này, tính năng quét QR sân (`SanQRResolveServlet` & `SanQRService`) đã cố ý bổ sung trường `sanId` thông qua factory `SanQRResolveDTO.okWithSanId(...)` để phục vụ API tiếp theo, nhưng test cũ `test19_resolveDtoDoesNotLeakInternalFields` chưa được cập nhật lại.

#### Hướng xử lý đã áp dụng
- Cập nhật `src/test/java/org/example/service/manager/SanQRServiceSmokeTest.java`:
  - Giữ nguyên kiểm tra không bao giờ lộ các trường nhạy cảm (`token`, `shortCode`, `coSoId`, `sanQRId`, `createdBy`, `updatedBy`).
  - Xác nhận bổ sung rằng ở các trạng thái lỗi (`notFound()`, `revoked()`), `dto.getSanId()` luôn là `null`.

---

### Lỗi 6: Xung đột Surefire Provider & Sai URL trang khách hàng khi chạy Selenium/TestNG E2E

#### Stack trace / Log tiêu biểu
```text
[INFO] Using configured provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] Using configured provider org.apache.maven.surefire.testng.TestNGProvider
...
[ERROR] org.example.e2e.VSportHeadlessE2ETest.test04_facilitiesPageRendersMockData <<< FAILURE!
java.lang.AssertionError: Giao diện phải hiển thị thương hiệu V-SPORT hoặc dữ liệu cơ sở mẫu expected [true] but found [false]
	at org.example.e2e.VSportHeadlessE2ETest.test04_facilitiesPageRendersMockData(VSportHeadlessE2ETest.java:182)
```

#### Nguyên nhân gốc rễ
1. Khi khai báo `maven-surefire-plugin` với `surefire-junit-platform` ở `<build>` chung và thêm `surefire-testng` ở `<profile id="e2e-testng">`, Maven gộp (merge) cả hai provider nên `-Pe2e-testng` chạy lặp lại toàn bộ 247 unit test JUnit 5 trước khi chạy TestNG.
2. Endpoint trang đặt sân thực tế của dự án là `/customer/dat-san` (khai báo tại `DatSanServlet`), không phải `/customer/home` (trả 404).
3. Cảnh báo Maven `'dependencies.dependency.version' for org.jetbrains:annotations:jar is either LATEST or RELEASE` xuất hiện trên mọi lần chạy build.

#### Hướng xử lý đã áp dụng
- Tách `maven-surefire-plugin` thành 2 Maven profile độc lập trong `pom.xml`:
  - `unit-junit5` (`activeByDefault = true`): chỉ chạy JUnit 5 Unit & Mock Integration Tests (`mvn test`).
  - `e2e-testng`: chỉ chạy bộ TestNG + Selenium Chrome Headless theo `testng.xml` (`mvn test -Pe2e-testng`).
- Cố định phiên bản `org.jetbrains:annotations` từ `RELEASE` sang `26.1.0`.
- Cập nhật `VSportHeadlessE2ETest` trỏ đúng các endpoint thực tế: `/`, `/?auth=login`, `/customer/dat-san`, `/customer/tai-khoan`, `/customer/gio-hang`.

---

## 2. Quá trình cấu hình CI/CD GitHub Actions (`.github/workflows/test.yml`)

### Kiến trúc Pipeline trên `ubuntu-latest`
1. **Trigger:** Chạy tự động khi `push` hoặc `pull_request` vào `main`, `master`, `develop`, và hỗ trợ kích hoạt thủ công qua `workflow_dispatch`.
2. **Môi trường độc lập không cần SQL Server / SMTP ngoài:**
   - Thiết lập biến môi trường toàn cục `VSPORT_MOCK_MODE: "true"` để toàn bộ ứng dụng tự động khởi tạo H2 In-Memory (chế độ tương thích `MODE=MSSQLServer`) và nạp dữ liệu mẫu từ `mock-data/vsport-mock-data.json`.
   - Thiết lập JDK 17 (`actions/setup-java@v4`, bản phân phối `temurin`) kèm `cache: maven` giúp tăng tốc độ build trên GitHub Actions.
3. **Cài đặt Chrome & ChromeDriver tương thích Headless trên Ubuntu:**
   - Sử dụng `browser-actions/setup-chrome@v1` với `chrome-version: stable` và `install-chromedriver: true`.
   - Truyền trực tiếp `CHROME_BIN` (`steps.setup-chrome.outputs.chrome-path`) và `CHROMEDRIVER_PATH` (`steps.setup-chrome.outputs.chromedriver-path`) vào `VSportHeadlessE2ETest`.
   - Cấu hình `ChromeOptions` chuyên biệt cho môi trường Linux không có màn hình (display) và chạy trong container:
     - `--headless=new` (chế độ headless chuẩn mới của Chrome)
     - `--no-sandbox` (tránh lỗi sandbox namespace trên Linux runner)
     - `--disable-dev-shm-usage` (tránh tràn `/dev/shm` dung lượng nhỏ trên container)
     - `--disable-gpu`, `--window-size=1920,1080`, `--remote-allow-origins=*`
4. **Chạy kiểm thử 2 pha & Bảo toàn báo cáo:**
   - **Pha 1 (Unit & Mock Integration - JUnit 5):** Chạy `mvn -B test -Dvsport.mock.mode=true`, sau đó sao lưu toàn bộ `target/surefire-reports/*` vào `target/ci-reports/unit-junit5/` (`if: always()`).
   - **Pha 2 (Selenium & TestNG Chrome Headless E2E):** Chạy `mvn -B test -Pe2e-testng ...`, tự khởi động Tomcat 10.1 nhúng trên cổng `18080`, thực thi 5 kịch bản UI E2E, chụp ảnh màn hình lưu vào `screenshots/` (kể cả tự động chụp `FAILED_<testName>.png` nếu có test fail trong `@AfterMethod`), và sao lưu báo cáo TestNG (`emailable-report.html`, `index.html`, `testng-results.xml`, `TEST-TestSuite.xml`) vào `target/ci-reports/e2e-testng/` (`if: always()`).
5. **Upload Artifacts (`actions/upload-artifact@v4`):**
   - Khai báo `if: always()` để luôn tải lên gói artifact `vsport-test-reports-and-screenshots` (lưu giữ 14 ngày) chứa:
     - `target/surefire-reports/`
     - `target/ci-reports/` (đủ cả báo cáo JUnit 5 lẫn TestNG HTML/XML)
     - `screenshots/` (ảnh chụp màn hình các bước E2E và ảnh lỗi nếu có)

---

## 3. Kết quả kiểm chứng cục bộ sau khi hoàn tất

| Hạng mục kiểm chứng | Lệnh thực thi | Kết quả |
|---|---|---|
| Biên dịch & Unit + Mock Integration Test (JUnit 5) | `mvn test` | **247 tests run, 0 Failures, 0 Errors, 0 Skipped (`BUILD SUCCESS`)** |
| Kiểm thử UI E2E Selenium + TestNG (Chrome Headless) | `mvn test -Pe2e-testng` | **5 tests run, 0 Failures, 0 Errors, 0 Skipped (`BUILD SUCCESS`)** |
| Ảnh chụp màn hình E2E (`screenshots/`) | Sinh tự động bởi `VSportHeadlessE2ETest` | **6 file PNG** (`01_landing_page.png` -> `06_customer_cart.png`) |
| Báo cáo Surefire & TestNG (`target/surefire-reports/`) | Sinh tự động bởi Surefire 3.2.5 | Đầy đủ XML JUnit, `testng-results.xml`, `emailable-report.html`, `index.html` |
| Kiểm tra cú pháp YAML `.github/workflows/test.yml` | Parse kiểm chứng cục bộ | Hợp lệ 100%, không lỗi thụt lề / cấu trúc |
