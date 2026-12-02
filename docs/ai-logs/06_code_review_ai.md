# Nhật ký AI: Code Review & Tối Ưu Hóa Mã Nguồn Kiểm Thử (Tuần 6 — Y6)

## 1. Ngữ cảnh & Mục tiêu
- **Dự án:** V-SPORT (`SOF309_SD21308_TY00256_THKChau`).
- **Giai đoạn:** Tuần 6 (Y6 — AI Code Review, tối ưu độ ổn định bộ kiểm thử, dọn mã nguồn thừa và hoàn thiện hồ sơ bảo vệ điểm A).
- **Phạm vi rà soát:** Toàn bộ tầng giả lập H2 (`org.example.mock.*`), cấu hình Maven (`pom.xml`), bộ Unit/Controller Test (`src/test/java/org/example/controllers/`, `controller/`, `service/`, `util/`), bộ Selenium POM + TestNG (`ui/pages/`, `ui/listeners/`, `e2e/`), CI/CD (`.github/workflows/test.yml`) và toàn bộ tài liệu trong `docs/`.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> **Prompt 1 (Review kỹ thuật & tìm nguyên nhân flaky test):**
> "Hãy review toàn bộ cấu hình `pom.xml`, `LocalServerLauncher.java`, `MockSchemaInitializer.java`, `BasePage.java`, `VSportHeadlessE2ETest.java` và `.github/workflows/test.yml`. Chỉ ra mọi điểm gây flaky test (lệch ClassLoader, lệch schema H2, xung đột Surefire, Chrome Password Manager, locator không ổn định, cảnh báo Maven) và đề xuất phương án tối ưu cụ thể."

> **Prompt 2 (Rà soát hồ sơ nghiệm thu điểm A & dọn mã thừa trước khi bảo vệ):**
> "Đối chiếu toàn bộ thư mục `src/test/`, `docs/`, `docs/ai-logs/` và `README.md` với checklist 6 tuần trong `docs/HUONG_DAN_CHI_TIET_6_TUAN.md`. Liệt kê các file mẫu còn sót lại, thiếu sót đánh số nhật ký AI hoặc chỗ tài liệu chưa đồng bộ với kết quả chạy thực tế để hoàn thiện trước buổi bảo vệ."

## 3. Kết quả do AI sinh ra (Raw Output)
AI tổng hợp 9 hạng mục cần tối ưu kỹ thuật và hồ sơ:
1. Lệch ClassLoader trên Embedded Tomcat (`ParallelWebappClassLoader` vs `'app'` classloader) gây `ClassCastException` khi load entity `TaiKhoan`.
2. Lệch DDL H2 Mock (`MockSchemaInitializer`) ở các cột `RequiresRefundReview`, `TrangThai` (`SanQRTokenHistory`), `ChiTietKeoID` (`ChiTietGhepKeo`) và constraint `UNIQUE` trên `SanQR`.
3. Cảnh báo/treo Mockito `byte-buddy-agent` trên JDK 21 khi thiếu cờ `-javaagent` tường minh.
4. Xung đột Surefire Provider khi cấu hình chung `surefire-junit-platform` và `surefire-testng`.
5. Chrome Password Manager chiếm focus làm rỗng `sendKeys()` sau lần đăng nhập đầu tiên trong cùng phiên trình duyệt.
6. Assertion ca đăng nhập sai (`test02`) ban đầu chỉ kiểm tra URL chưa đổi, chưa kiểm tra nội dung thông báo lỗi trong `#toastMessage`.
7. Cảnh báo Maven do `org.jetbrains:annotations` dùng `<version>RELEASE</version>`.
8. Còn sót file mẫu giả lập `SampleControllerTest.java` của template ban đầu; `DangNhapServletTest` chưa gắn đầy đủ mã `TC_AUTH_*` và `@Timeout`.
9. Thư mục `docs/ai-logs/` trước khi rà soát mới có 4 file và bị lệch đánh số (`05_code_review_ai.md` thay vì đủ 6 file `01` → `06`); cần bổ sung hướng dẫn triển khai nhanh `docs/CAI_DAT_VA_TRIEN_KHAI.md` riêng để giữ nguyên `README.md` gốc của giảng viên.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

| STT | Hạng mục phát hiện | Tối ưu đã kiểm chứng & áp dụng |
| :---: | :--- | :--- |
| **1** | **Lệch ClassLoader trên Tomcat nhúng** | Bật parent-first delegation (`WebappLoader.setDelegate(true)`) trong `LocalServerLauncher.java`. |
| **2** | **Lệch Schema H2 Mock so với Entity JPA** | Đồng bộ đầy đủ DDL tại `MockSchemaInitializer.java`, loại bỏ toàn bộ `JdbcSQLSyntaxErrorException`. |
| **3** | **Mockito `byte-buddy-agent` trên JDK 17/21** | Khai báo `-XX:+IgnoreUnrecognizedVMOptions -XX:+EnableDynamicAgentLoading -javaagent:...` trong `pom.xml`. |
| **4** | **Xung đột Maven Surefire Provider** | Tách 2 profile độc lập: `unit-junit5` (`activeByDefault=true`) và `e2e-testng`. |
| **5** | **Chrome Password Manager làm rỗng `sendKeys()`** | Tắt `credentials_enable_service` & `profile.password_manager_enabled` trong `ChromeOptions`, bổ sung `waitForPageReady()` và fallback JS dispatch `input`/`change` trong `BasePage.type()`. |
| **6** | **Assertion đăng nhập sai chưa chặt** | Bổ sung `LoginPage.waitForErrorToastMessage()` kiểm tra `#successToast.active.error` và đối chiếu nội dung `#toastMessage`. |
| **7** | **Cảnh báo phiên bản động `RELEASE`** | Cố định `org.jetbrains:annotations` về phiên bản `26.1.0` trong `pom.xml`. |
| **8** | **Dọn file mẫu & chuẩn hóa truy vết TC ID** | Xóa file mẫu giả lập `SampleControllerTest.java`, bổ sung mã `TC_AUTH_*` và `@Timeout` cho `DangNhapServletTest.java` để đồng bộ với `docs/TEST_CASES.md`. |
| **9** | **Hoàn thiện đủ 6 file `docs/ai-logs/` & tài liệu** | Chuẩn hóa đủ 6 file `01_test_design_ai.md` → `06_code_review_ai.md` đúng mẫu 4 mục, bổ sung hướng dẫn triển khai `docs/CAI_DAT_VA_TRIEN_KHAI.md` và đồng bộ `docs/KIEM_TRA_VA_CHUNG_MINH_Y1_Y6.md` (giữ nguyên `README.md` template gốc của giảng viên). |
| **10** | **Rà soát trước khi push lần cuối (02/12/2026)** | Thêm `SOF309_SD21308_TY00256_THKChau/` vào `.gitignore` để chặn đẩy nhầm thư mục runtime Smart Tomcat; giữ nguyên `README.md` gốc của giảng viên; bỏ tham chiếu file SQL cũ trong `docs/CAI_DAT_VA_TRIEN_KHAI.md`; sửa đánh số mục trong `04_debug_logs_ai.md` cho đúng chuẩn 4 mục. |

- **Lưu ý phản biện sau khi review:** Không xóa gói `com.poly.sof309.ui.*` vì `ManagerCrudFlowTestNGTest` và `AuthDataDrivenTestNGTest` đang được tham chiếu trong `docs/TEST_CASES.md` và phục vụ bộ kiểm thử Data-Driven bổ sung; chỉ xóa duy nhất file mẫu giả lập `SampleControllerTest.java` không gọi mã nguồn thật.
- **Kết quả chạy lại toàn bộ sau Code Review (cập nhật 02/12/2026):**
  - **Chạy Web local (Smart Tomcat 11 + H2 Mock Mode):** Khởi động `7746 ms` tại `http://localhost:8080/Backend_java`, 6 tài khoản mẫu hoạt động, `DatSanServlet` & `JPAUtil` chạy ổn định.
  - **`mvn test`:** **370 tests run, 0 Failures, 0 Errors — `BUILD SUCCESS`** (1 test skipped là UI test tùy chọn trong `LoginTest`).
  - **`mvn test -Pe2e-testng`:** **8/8 lượt chạy PASS (`0 Failures, 0 Errors, 0 Skipped`) — `BUILD SUCCESS`**, 12 ảnh quy trình + 7 ảnh minh chứng listener trong `screenshots/`.
  - **Hồ sơ nộp bài:** Đủ trọn bộ 6/6 file trong `docs/ai-logs/`, 0 link hỏng trong `README.md`/`docs/`, `.gitignore` chặn sạch thư mục build/IDE/Tomcat tạm và `.github/workflows/test.yml` hợp lệ 100%.
