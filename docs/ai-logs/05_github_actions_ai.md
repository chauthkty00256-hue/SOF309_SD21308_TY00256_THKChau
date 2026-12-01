# Nhật ký AI: Cấu Hình Pipeline CI/CD GitHub Actions (Tuần 5 — Y5)

## 1. Ngữ cảnh & Mục tiêu
- **Dự án:** V-SPORT (Java 17, Maven WAR, JUnit 5, Selenium 4 + TestNG, Embedded Tomcat 10.1, H2 + JSON Mock Mode).
- **Giai đoạn:** Tuần 5 (Y5 — Tự động hóa kiểm thử CI/CD trên GitHub Actions).
- **Mục tiêu:** Thiết lập file `.github/workflows/test.yml` chạy hoàn toàn tự động trên runner `ubuntu-latest` mỗi khi `push` / `pull_request` hoặc chạy thủ công (`workflow_dispatch`), đáp ứng các yêu cầu:
  - Không phụ thuộc SQL Server / SMTP / Cloudinary ngoài nhờ bật `VSPORT_MOCK_MODE="true"`.
  - Chạy trọn bộ **Pha 1: Unit & Mock Integration Tests (JUnit 5)** và **Pha 2: Selenium POM + TestNG ở chế độ Chrome Headless**.
  - Lưu trữ và upload báo cáo Surefire/TestNG (`emailable-report.html`, `testng-results.xml`, `TEST-*.xml`) cùng thư mục `screenshots/` lên **GitHub Artifacts** với điều kiện `if: always()`.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> **Prompt 1 (Khởi tạo workflow CI chạy song song JUnit 5 & Selenium Chrome Headless trên Ubuntu):**
> "Viết file `.github/workflows/test.yml` cho dự án Maven V-SPORT (Java 17) chạy trên `ubuntu-latest`. Pipeline cần cài JDK 17 (Temurin) kèm Maven cache, cài Google Chrome stable và ChromeDriver cho Linux, chạy lần lượt `mvn test` (JUnit 5) và `mvn test -Pe2e-testng` (Selenium Headless + Embedded Tomcat cổng 18080) với `VSPORT_MOCK_MODE=true`, rồi upload toàn bộ báo cáo Surefire/TestNG và thư mục `screenshots/` lên GitHub Artifacts kể cả khi có test thất bại."

> **Prompt 2 (Xử lý ghi đè `target/surefire-reports/` giữa 2 pha và xung đột provider Maven):**
> "Khi chạy liên tiếp 2 lệnh `mvn test` và `mvn test -Pe2e-testng`, báo cáo của Pha 1 trong `target/surefire-reports/` bị Pha 2 ghi đè hoặc gộp lẫn lộn; đồng thời chạy `-Pe2e-testng` lại chạy lặp cả unit test JUnit 5. Hãy tối ưu lại cấu hình profile trong `pom.xml` và bước archive báo cáo trong `.github/workflows/test.yml`."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Bản nháp ban đầu của AI đề xuất:**
  - Dùng `actions/checkout@v4`, `actions/setup-java@v4` (JDK 17 Temurin, `cache: maven`), `browser-actions/setup-chrome@v1` (`chrome-version: stable`, `install-chromedriver: true`).
  - Chạy 1 lệnh `mvn clean test` chung cho cả JUnit 5 và TestNG.
  - Upload trực tiếp `target/surefire-reports/` và `screenshots/` bằng `actions/upload-artifact@v4`.
- **Vấn đề phát hiện khi kiểm thử bản nháp của AI:**
  1. Khai báo cả `surefire-junit-platform` và `surefire-testng` cùng lúc làm Maven Surefire chạy trùng lặp 2 lần toàn bộ unit test khi kích hoạt `-Pe2e-testng`.
  2. Không truyền `chrome-path` và `chromedriver-path` từ `steps.setup-chrome.outputs` vào lệnh Maven có thể gây lệch phiên bản ChromeDriver trên runner Linux.
  3. Chưa sao lưu riêng thư mục báo cáo từng pha, khiến khi tải Artifact không tách biệt được báo cáo Unit Test (JUnit 5) với báo cáo E2E (TestNG HTML/XML).
  4. Chưa đặt `timeout-minutes` và `if: ${{ !cancelled() }}` nên nếu Pha 1 lỗi, Pha 2 không chạy để thu thập báo cáo UI tổng thể.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Các tối ưu đã tự áp dụng vào `pom.xml` và `.github/workflows/test.yml`:**
  1. **Tách 2 Maven Profile độc lập trong `pom.xml`:**
     - `unit-junit5` (`activeByDefault = true`): chỉ nạp `surefire-junit-platform`, loại trừ các script DB thủ công (`org/example/*Test.java`) và thư mục `org/example/e2e/**`.
     - `e2e-testng`: chỉ nạp `surefire-testng` và trỏ trực tiếp tới `<suiteXmlFile>testng.xml</suiteXmlFile>`.
  2. **Truyền tường minh đường dẫn Chrome & ChromeDriver trên Ubuntu:**
     - Gắn `id: setup-chrome` cho bước `browser-actions/setup-chrome@v1`, sau đó truyền `-Dchrome.binary="${CHROME_BIN}"` và `-Dwebdriver.chrome.driver="${CHROMEDRIVER_PATH}"` kèm `-Dheadless=true -De2e.port=18080`.
     - Trong `VSportHeadlessE2ETest`, cấu hình `ChromeOptions` chuẩn Linux Headless: `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, `--disable-gpu`, `--window-size=1920,1080`, `--remote-allow-origins=*`.
  3. **Bảo toàn báo cáo cả 2 pha trước khi upload Artifact:**
     - Thêm 2 bước sao lưu (`if: always()`): sao lưu báo cáo JUnit 5 vào `target/ci-reports/unit-junit5/` và báo cáo TestNG/Selenium vào `target/ci-reports/e2e-testng/`.
     - Bước cuối dùng `actions/upload-artifact@v4` (`if: always()`, `retention-days: 14`) tải lên gói `vsport-test-reports-and-screenshots` gồm `target/surefire-reports/`, `target/ci-reports/` và `screenshots/`.
  4. **Kiểm chứng thực tế:**
     - Kiểm tra cú pháp YAML hợp lệ (9 bước, `timeout-minutes: 20`, `MAVEN_OPTS: "-Xmx1024m"`).
     - Khi đẩy code lên GitHub (`SOF309_SD21308_TY00256_THKChau`), tab **Actions** chạy xanh ✅ (~1 phút 20 giây) và tải được đầy đủ gói artifact `vsport-test-reports-and-screenshots`.
