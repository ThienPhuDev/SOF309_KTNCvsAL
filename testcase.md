# Danh sách Test Case — Pet Spa Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 18 TC (31 lượt chạy) | Service & Phân vùng/Giá trị biên (30 Pass, 1 Fail — Bug #1) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 12 TC (5 `smoke`) | Servlet + Mockito (11 Pass, 1 Fail — Bug #2; `smoke`: 5/5 Pass) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 10 TC | E2E UI + ExtentReport + Screenshot (9 Pass, 1 Fail — Bug #3) |
| **Tổng cộng** | **≥ 28** | **40 TC (53 lượt chạy)** | **Phát hiện đủ 3/3 Seeded Bugs theo `BUSINESS_RULES.md`** |

---

## 2. JUnit 5 Test Cases (`AuthService`, `PackageService`, `SpaBillService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản active hợp lệ | `username="admin", password="Admin123"` | Trả về đối tượng `User` có `role="ADMIN"`, `active=true` | Trả về `User(admin, ADMIN, active=true)` | Pass |
| TC_JU_02 | Đăng nhập thất bại khi sai mật khẩu hoặc tài khoản rỗng | `("admin","WrongPass1")`, `("   ","Admin123")`, `(null,"Admin123")`, `("admin","")` | Trả về `null` | Trả về `null` cho cả 4 trường hợp | Pass |
| TC_JU_03 | Đăng nhập tài khoản bị khóa ném `IllegalStateException` | `username="locked", password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException` chứa `"khóa"` | Pass |
| TC_JU_04 | Kiểm tra biên và negative mật khẩu không hợp lệ (`BR-AUTH-02`) | `null`, `""`, `"ab123"` (5 ký tự), `"a1 b2c3"` (có dấu cách), `"123456"`, `"abcdef"`, 33 ký tự | `isValidPassword` trả về `false` | Trả về `false` cho cả 7 giá trị | Pass |
| TC_JU_05 | Kiểm tra giá trị biên mật khẩu hợp lệ (6 và 32 ký tự) | `"abc123"` (6 ký tự), `"Abcdef12345678901234567890123456"` (32 ký tự) | `isValidPassword` trả về `true` | Trả về `true` cho cả 2 biên | Pass |
| TC_JU_06 | Đăng ký tài khoản mới thành công và chặn trùng username/email | `("new_staff01", "newstaff01@example.com", "Staff123", "Staff123")` sau đó đăng ký lại trùng username/email | Lần 1 trả về `User(role="USER", active=true)`; lần 2, 3 ném `IllegalArgumentException` | Tạo thành công lần 1 và chặn trùng đúng đặc tả | Pass |
| TC_JU_07 | Đăng ký thất bại khi username sai định dạng hoặc `confirmPassword` không khớp | `username="ab"` (< 3 ký tự); `password="Pass123", confirmPassword="Pass456"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` đúng đặc tả | Pass |
| TC_JU_08 | Tạo gói mới hợp lệ và chuẩn hóa mã gói uppercase | `code="  pk-099 "`, `name="  Tắm Thư Giãn  "`, `basePrice=250000`, `dailySlots=10`, `petType=" Chó & Mèo "` | Lưu thành công với `code="PK-099"`, các trường chuỗi được `trim()` | Lưu đúng `PK-099`, `Tắm Thư Giãn`, `Chó & Mèo` | Pass |
| TC_JU_09 | Tạo gói thất bại khi trùng mã (không phân biệt hoa/thường) hoặc mã sai regex | `code="pk-001"` (trùng `PK-001`), `code="AB"` (< 3 ký tự), `code="PK@123"` (ký tự đặc biệt) | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cho cả 3 trường hợp | Pass |
| TC_JU_10 | Kiểm tra giá trị biên `basePrice` không hợp lệ | `basePrice = 0`, `-1000`, `20_000_001` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cho cả 3 giá trị biên | Pass |
| TC_JU_11 | Kiểm tra giá trị biên `dailySlots` (0, 100 hợp lệ; -1, 101 lỗi) | `dailySlots = 0` (`basePrice=1`), `dailySlots = 100` (`basePrice=20_000_000`), `-1`, `101` | `0` và `100` lưu thành công; `-1` và `101` ném `IllegalArgumentException` | Đúng theo đặc tả biên | Pass |
| TC_JU_12 | Cập nhật gói giữ nguyên mã của chính nó và chặn trùng mã gói khác | `update(1, "pk-001", ...)` hợp lệ; `update(1, "PK-002", ...)` và `update(9999, ...)` | Cập nhật ID 1 thành công; trùng mã gói khác hoặc ID không tồn tại ném `IllegalArgumentException` | Hoạt động đúng đặc tả | Pass |
| TC_JU_13 | Tìm kiếm theo từ khóa không phân biệt hoa/thường và xóa gói theo ID | `search("   ")`, `search("pk-002")`, `delete(5)`, `delete(9999)` | `search("   ")` trả về 5 gói; `search("pk-002")` trả về 1 gói; `delete(5)` xóa thành công; `delete(9999)` ném lỗi | Đúng theo đặc tả | Pass |
| TC_JU_14 | Tính hóa đơn theo số lượng thú cưng không có mã giảm giá (`BR-SPA-02`) | `(200000,1,null)`, `(200000,2,null)`, `(200000,4,null)`, `(200000,5,null)`, `(200000,20,null)` | Lần lượt: `200000`, `360000`, `720000`, `850000`, `3400000` | Trả về đúng cả 5 mốc biên | Pass |
| TC_JU_15 | Áp dụng mã `PAW15` khi `afterGroup >= 600.000` và giới hạn tối đa `300.000` | `(300000, 3, "paw15")` và `(500000, 6, "PAW15")` | `688500` và `2250000` | Trả về `688500.0` và `2250000.0` | Pass |
| TC_JU_16 | Mã `PAW15` khi `subtotal >= 600.000` nhưng `afterGroup < 600.000` không giảm thêm (`BR-SPA-03`) | `basePrice=300000, petsCount=2, memberCode="PAW15"` (`subtotal=600000`, `afterGroup=540000`) | Trả về `540000` (không giảm thêm `PAW15` vì `afterGroup < 600.000`) | Trả về `459000.0` (do code DEV kiểm tra `subtotal >= 600_000` thay vì `afterGroup >= 600_000`) | **Fail (Bug #1)** |
| TC_JU_17 | Áp dụng mã `VIPPET25` không yêu cầu tối thiểu và giới hạn giảm tối đa `600.000` | `(100000, 1, "VIPPET25")` và `(600000, 5, " vippet25 ")` | `75000` và `1950000` | Trả về `75000.0` và `1950000.0` | Pass |
| TC_JU_18 | Đầu vào không hợp lệ trong `calculateBill` | `basePrice=0`, `petsCount=0`, `petsCount=21`, `memberCode="INVALID_CODE"` | Ném `IllegalArgumentException` | Ném `IllegalArgumentException` cho cả 4 trường hợp | Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | Kết hợp `LoginServlet` + Mock `HttpServletRequest`, `HttpServletResponse`, `RequestDispatcher` (`session == null`) | Forward về `/WEB-INF/views/login.jsp` | Forward đúng `/WEB-INF/views/login.jsp` | Pass |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | Kết hợp `LoginServlet` + Mock `HttpSession` có `currentUser` (`User` admin) | Redirect `/packages`, không forward `login.jsp` | Redirect `/packages` | Pass |
| TC_NG_03 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập thành công | Kết hợp `LoginServlet` + Mock `AuthService.login()` trả về `User` + `HttpSession` | Lưu `currentUser` vào session & redirect `/packages` | Lưu session & redirect `/packages` | Pass |
| TC_NG_04 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | Kết hợp `LoginServlet` + Mock `AuthService.login("locked","Locked123")` ném `IllegalStateException` | Gán `error="Tài khoản đã bị khóa"` & forward `login.jsp` | Gán `error` & forward `login.jsp` | Pass |
| TC_NG_05 | `regression` | `RegisterServlet.doGet` mở trang đăng ký | Kết hợp `RegisterServlet` + Mock `RequestDispatcher` | Forward về `/WEB-INF/views/register.jsp` | Forward đúng `/WEB-INF/views/register.jsp` | Pass |
| TC_NG_06 | `smoke`, `regression` | `RegisterServlet.doPost` đăng ký hợp lệ | Kết hợp `RegisterServlet` + Mock `AuthService.register()` trả về `User` mới | Redirect `/login?registered=true` | Redirect `/login?registered=true` | Pass |
| TC_NG_07 | `regression` | `RegisterServlet.doPost` dữ liệu không hợp lệ | Kết hợp `RegisterServlet` + Mock `AuthService.register()` ném `IllegalArgumentException` | Gán attribute `error` & forward `register.jsp` | Gán `error` & forward `register.jsp` | Pass |
| TC_NG_08 | `smoke`, `regression` | `LogoutServlet.doGet` khi đang có session | Kết hợp `LogoutServlet` + Mock `HttpSession` đang tồn tại | Gọi `session.invalidate()` & redirect `/login` | Gọi `invalidate()` & redirect `/login` | Pass |
| TC_NG_09 | `smoke`, `regression` | `PackageServlet.doGet` khi chưa đăng nhập | Kết hợp `PackageServlet` + Mock `PackageService` (`session == null`) | Redirect `/login`, không gọi `packageService.findAll()` | Redirect `/login`, không gọi `findAll()` | Pass |
| TC_NG_10 | `regression` | `PackageServlet.doGet` đã đăng nhập có từ khóa tìm kiếm | Kết hợp `PackageServlet` + Mock `HttpSession` (`currentUser`) + `PackageService.search("Mèo")` | Gọi `search("Mèo")`, gán `keyword`, forward `packages.jsp` | Gọi `search("Mèo")` & forward `packages.jsp` | Pass |
| TC_NG_11 | `regression` | `PackageServlet.doPost` khi chưa đăng nhập (`BR-PKG-01`) | Kết hợp `PackageServlet` + Mock `PackageService` (`session == null`, `action="delete"`, `id="1"`) | Redirect `/login`, tuyệt đối không gọi `packageService.delete(1)` | `PackageServlet.doPost` vẫn gọi `packageService.delete(1)` do thiếu kiểm tra `isAuthenticated(req)` | **Fail (Bug #2)** |
| TC_NG_12 | `regression` | `PackageServlet.doPost` đã đăng nhập tạo mới gói hợp lệ | Kết hợp `PackageServlet` + Mock `HttpSession` (`currentUser`) + `PackageService.create(...)` | Gọi `create(...)`, gán `success`, forward `packages.jsp` | Gọi `create(...)`, gán `success`, forward `packages.jsp` | Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `packages.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công với dữ liệu động | Mở `/register` -> nhập `user_<timestamp>`, email động, `Pass123`, `Pass123` -> bấm `#btn-register` | Chuyển hướng `/login?registered=true`, hiển thị `#success-msg` | Chuyển hướng `/login?registered=true`, hiển thị thông báo thành công | Pass |
| TC_SE_02 | Đăng ký thất bại khi mật khẩu xác nhận không khớp | Mở `/register` -> nhập `fail_<timestamp>`, email động, `Pass123`, `Wrong456` -> bấm `#btn-register` | Giữ nguyên `/register`, hiển thị `#error-msg` chứa `"không khớp"` | Giữ nguyên `/register`, hiển thị `#error-msg` đúng thông báo | Pass |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/packages`, hiển thị `#welcome-user` chứa `"admin"` | Chuyển hướng `/packages`, hiển thị `Xin chào, admin` | Pass |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Giữ nguyên `/login`, hiển thị `#error-msg` chứa `"khóa"` | Giữ nguyên `/login`, hiển thị `Tài khoản đã bị khóa` | Pass |
| TC_SE_05 | Đăng xuất từ `/packages` | Đăng nhập `staff`/`Staff123` -> bấm `#btn-logout` | Chuyển hướng về `/login` | Chuyển hướng về `/login` | Pass |
| TC_SE_06 | Truy cập `/packages` khi chưa đăng nhập | Mở trực tiếp `/packages` khi chưa có session | Tự động chuyển hướng về `/login` | Tự động chuyển hướng về `/login` | Pass |
| TC_SE_07 | Tạo mới gói Spa với mã động `PK-<6 số cuối timestamp>` | Đăng nhập `admin` -> nhập mã `PK-xxxxxx`, tên, giá `350000`, suất `8`, loại -> bấm `#btn-save` | Hiển thị `#success-msg` và dòng `PK-xxxxxx` xuất hiện trong `#package-table` | Hiển thị thông báo thành công và có trong bảng | Pass |
| TC_SE_08 | Tìm kiếm gói Spa theo từ khóa `PK-001` | Đăng nhập `admin` -> nhập `"PK-001"` vào `#search-input` -> bấm `#btn-search` | Bảng chỉ hiển thị 1 dòng `PK-001` | Bảng hiển thị đúng 1 dòng `PK-001` | Pass |
| TC_SE_09 | Sửa gói Spa (`#btn-edit` -> đổi tên -> `#btn-save`) (`BR-PKG-07`) | Đăng nhập `admin` -> tạo gói động -> bấm nút Sửa của gói -> đổi tên thành `"Gói Đã Cập Nhật"` -> bấm `#btn-save` | Cập nhật đúng bản ghi hiện có, không báo lỗi trùng mã | Hiển thị `#error-msg` `"Mã gói đã tồn tại"` do `packages.jsp` đặt `name="packageId"` thay vì `name="id"` | **Fail (Bug #3)** |
| TC_SE_10 | Xóa gói Spa vừa tạo (`#btn-delete`) | Đăng nhập `admin` -> tạo gói động -> bấm nút Xóa của gói đó | Hiển thị `#success-msg` chứa `"xóa"` và gói biến mất khỏi `#package-table` | Xóa thành công và không còn trong bảng | Pass |
