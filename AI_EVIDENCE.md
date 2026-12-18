# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Đảm bảo các quy tắc nghiệp vụ trong `BUSINESS_RULES.md` được kiểm chứng đầy đủ từ tầng Service (Unit Test), tầng Servlet (Integration/Mock Test) đến luồng người dùng cuối trên trình duyệt (E2E UI Test), đồng thời phát hiện chính xác các lỗi sai khác trong mã nguồn DEV mà không sửa trực tiếp vào `src/main/`.
- **Phạm vi kiểm thử:** `AuthService`, `PackageService`, `SpaBillService` (JUnit 5); `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet` (TestNG + Mockito); Luồng E2E `login.jsp`, `register.jsp`, `packages.jsp` (Selenium POM).
- **Công cụ & Môi trường:** Java 17+ (thực thi thực tế trên JDK 25), Maven 3.10.1, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0 (Chrome `--headless=new`), ExtentReports 5.1.2, Embedded Tomcat 10.1.34, GitHub Actions CI/CD.
- **Chiến lược dữ liệu test:**
  - JUnit 5: Reset `DataStore.getInstance().reset()` trước mỗi test (`@BeforeEach`), dùng `@ParameterizedTest` cho phân vùng tương đương và giá trị biên (`6/32` ký tự mật khẩu, `0/100` suất, `1..20` thú cưng, ngưỡng `600.000` VNĐ).
  - TestNG: Cô lập Servlet bằng Mockito mock cho `AuthService`, `PackageService`, `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`; phân nhóm `smoke` (5 TC cốt lõi) và `regression` (12 TC).
  - Selenium: Sinh dữ liệu động theo timestamp (`user_<timestamp>`, `PK-<6 số cuối timestamp>`) để chạy lặp lại nhiều lần liên tiếp mà không xung đột dữ liệu trên RAM của `AppServer`.
- **Tiêu chí Pass/Fail & Hoàn thành:** Đạt ≥ 28 Test Case (thực hiện 40 TC), xuất đầy đủ Surefire Report, TestNG HTML Report, Extent Report + Screenshot, chạy tự động trên GitHub Actions, và ghi nhận trung thực các Test Case Fail phát hiện Bug so với `BUSINESS_RULES.md`.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:** `"Đọc file BUSINESS_RULES.md làm ngữ cảnh RAG duy nhất. Áp dụng phân vùng tương đương, giá trị biên và negative test để thiết kế tối thiểu 28 Test Case chia làm 3 phần (JUnit 5 >= 12 TC cho AuthService/PackageService/SpaBillService, TestNG >= 8 TC có >= 3 smoke cho Servlet, Selenium POM >= 8 TC cho Register/Login/Packages CRUD) theo đúng format bảng trong testcase.md."`
- **Kết quả AI & Hiệu chỉnh của sinh viên:** AI sinh ra 40 Test Case bao phủ đủ các quy tắc `BR-AUTH`, `BR-PKG`, `BR-SPA`. Sinh viên rà soát lại để bổ sung case biên quan trọng cho `PAW15` (`subtotal >= 600_000` nhưng `afterGroup < 600_000`), case `doPost` chưa xác thực trên `/packages`, và chuẩn hóa dữ liệu động `PK-<6 số cuối timestamp>` cho Selenium.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** `"Sinh 3 class Unit Test JUnit 5 trong com.demo.junit (AuthServiceTest, PackageServiceTest, SpaBillServiceTest) sử dụng @BeforeEach DataStore.getInstance().reset(), @ParameterizedTest với @CsvSource/@ValueSource/@NullAndEmptySource và Assertions theo đúng testcase.md."`
- **Kết quả AI & Hiệu chỉnh của sinh viên:** AI sinh code JUnit 5 sạch và chạy được ngay. Khi chạy `mvn test -Pjunit`, `TC_JU_16` (`calculateBill_Paw15AfterGroupBelow600k_ShouldNotApplyDiscount`) bị **FAIL** (Expected: `540000.0`, Actual: `459000.0`) — phát hiện chính xác **Bug #1** tại `SpaBillService.java`.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** `"Sinh 4 class TestNG trong com.demo.testng (LoginServletTestNG, RegisterServletTestNG, LogoutServletTestNG, PackageServletTestNG) mock HttpServletRequest, HttpServletResponse, HttpSession, RequestDispatcher và Service bằng Mockito, phân groups smoke và regression, cấu hình testng.xml."`
- **Kết quả AI & Hiệu chỉnh của sinh viên (Failure – Lý do sai – Cách sửa):**
  - *Failure:* Khi chạy `mvn test -Ptestng -Dgroups=smoke` trên JDK 25, Mockito inline mock maker báo lỗi `MockitoException: Could not modify all classes [class java.lang.Object, class com.demo.service.AuthService]`.
  - *Lý do sai:* Phiên bản ByteBuddy đi kèm Mockito 5.14.2 chưa hỗ trợ inline instrumentation cho JDK 25.
  - *Cách sửa:* Tạo file `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` với nội dung `mock-maker-subclass` (không sửa code DEV `src/main/`). Sau khi sửa, `smoke` pass 5/5 và bộ full phát hiện **Bug #2** tại `TC_NG_11` (`PackageServlet.doPost` gọi `delete(1)` khi `session == null`).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:** `"Xây dựng Page Object Model trong com.demo.selenium.pages (LoginPage, RegisterPage, PackagesPage) và các class test trong com.demo.selenium.tests kế thừa BaseSeleniumTest tự khởi động Embedded Tomcat nếu port 8080 chưa mở, chạy Chrome --headless=new, xuất ExtentSparkReporter và chụp ảnh màn hình."`
- **Kết quả AI & Hiệu chỉnh của sinh viên (Failure – Lý do sai – Cách sửa):**
  - *Failure:* Lần chạy đầu xuất hiện cảnh báo `NoSuchSessionException: Session ID is null. Using WebDriver after calling quit()` trong `TestWatcher`, khiến ảnh chụp màn hình không được lưu.
  - *Lý do sai:* Trong vòng đời JUnit 5, `@AfterEach` (gọi `driver.quit()`) chạy trước `TestWatcher.testSuccessful` / `testFailed`.
  - *Cách sửa:* Chuyển `quitDriver()` vào khối `finally` bên trong `TestWatcher.testSuccessful` và `TestWatcher.testFailed` để đảm bảo chụp screenshot xong mới đóng `WebDriver`. Kết quả thu đủ 10 ảnh PNG và `selenium-report.html`, đồng thời `TC_SE_09` **FAIL** phát hiện chính xác **Bug #3**.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **BUG-01 (`SpaBillService.java` dòng 48 — JUnit `TC_JU_16`):** Kiểm tra điều kiện mã `PAW15` trên `subtotal >= 600_000` thay vì `afterGroup >= 600_000` theo `BR-SPA-03`.
  2. **BUG-02 (`PackageServlet.java` dòng 47 — TestNG `TC_NG_11`):** Phương thức `doPost()` thiếu kiểm tra `isAuthenticated(req)`, cho phép request chưa đăng nhập thực hiện thêm/sửa/xóa dữ liệu, vi phạm `BR-PKG-01`.
  3. **BUG-03 (`packages.jsp` dòng 53 — Selenium `TC_SE_09`):** Input ẩn lưu ID gói sửa đặt `name="packageId"` trong khi `PackageServlet.doPost()` đọc `req.getParameter("id")`, khiến thao tác Sửa bị hiểu nhầm là Tạo mới và báo lỗi trùng mã gói, vi phạm `BR-PKG-07`.
