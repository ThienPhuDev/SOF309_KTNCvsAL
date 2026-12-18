# Bug Report — Pet Spa Mini (SOF309)

> Tài liệu tổng hợp các lỗi thực tế phát hiện trong quá trình chạy kiểm thử tự động bám sát đặc tả chuẩn `BUSINESS_RULES.md`. Theo nguyên tắc bài thi, **không sửa trực tiếp vào mã nguồn DEV (`src/main/`)** mà chỉ ghi nhận và đề xuất mã sửa.

---

## 1. BUG-01: Sai điều kiện ngưỡng áp dụng mã giảm giá `PAW15`
- **Bug ID:** `BUG-01`
- **Loại kiểm thử:** Unit Test (JUnit 5 — `SpaBillServiceTest.calculateBill_Paw15AfterGroupBelow600k_ShouldNotApplyDiscount` / `TC_JU_16`)
- **Địa chỉ file:** `src/main/java/com/demo/service/SpaBillService.java` (dòng 48)
- **Lý do lỗi:** Theo quy tắc `BR-SPA-03` trong `BUSINESS_RULES.md`, mã `PAW15` chỉ được áp dụng khi tổng tiền **sau khi đã trừ giảm giá nhóm** đạt tối thiểu 600.000 VNĐ (`afterGroup >= 600_000`). Tuy nhiên, mã nguồn hiện tại đang kiểm tra trên `subtotal >= MIN_AFTER_GROUP_FOR_PAW15`, dẫn đến trường hợp `basePrice = 300_000`, `petsCount = 2` (`subtotal = 600_000`, `afterGroup = 540_000 < 600_000`) vẫn bị trừ thêm 15% còn `459_000` thay vì `540_000`.
- **Code sửa recommend (Không sửa trực tiếp vào file source):**
```java
case "PAW15":
    if (afterGroup >= MIN_AFTER_GROUP_FOR_PAW15) {
        memberDiscount = Math.min(afterGroup * 0.15, MAX_PAW15_DISCOUNT);
    }
    break;
```

---

## 2. BUG-02: Lỗ hổng phân quyền tại `PackageServlet.doPost()` khi chưa đăng nhập
- **Bug ID:** `BUG-02`
- **Loại kiểm thử:** Servlet Integration Test (TestNG + Mockito — `PackageServletTestNG.testDoPost_Unauthenticated_MustRedirectAndNotModifyData` / `TC_NG_11`)
- **Địa chỉ file:** `src/main/java/com/demo/servlet/PackageServlet.java` (dòng 46–47)
- **Lý do lỗi:** Theo quy tắc `BR-PKG-01` trong `BUSINESS_RULES.md`, **mọi thao tác** `GET` và `POST` trên `/packages` đều bắt buộc kiểm tra phiên đăng nhập (`session != null && session.getAttribute("currentUser") != null`) và chuyển hướng về `/login` nếu chưa đăng nhập. Hiện tại `doGet()` có kiểm tra `isAuthenticated(req)`, nhưng `doPost()` lại bỏ qua bước này, cho phép request `POST /packages` chưa xác thực thực thi `create`, `update`, `delete` trực tiếp lên `PackageService`.
- **Code sửa recommend (Không sửa trực tiếp vào file source):**
```java
@Override
public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    if (!isAuthenticated(req)) {
        resp.sendRedirect(req.getContextPath() + "/login");
        return;
    }
    req.setCharacterEncoding("UTF-8");
    resp.setCharacterEncoding("UTF-8");
    // ... phần xử lý còn lại giữ nguyên
}
```

---

## 3. BUG-03: Sai tên thuộc tính `name` của input ẩn `#package-id` khiến chức năng Sửa gói tạo mới/báo lỗi trùng mã
- **Bug ID:** `BUG-03`
- **Loại kiểm thử:** E2E UI Test (Selenium WebDriver POM — `PackageSeleniumTest.editPackage_UpdateName_UpdatesExistingRecord` / `TC_SE_09`)
- **Địa chỉ file:** `src/main/webapp/WEB-INF/views/packages.jsp` (dòng 53)
- **Lý do lỗi:** Theo quy tắc `BR-PKG-07` trong `BUSINESS_RULES.md`, khi người dùng bấm nút **Sửa** (`#btn-edit-{id}`) và bấm **Lưu gói** (`#btn-save`), hệ thống phải cập nhật đúng bản ghi có `id` đó. Trên `packages.jsp`, thẻ `<input type="hidden" id="package-id" name="packageId" value=""/>` đang đặt `name="packageId"`, trong khi `PackageServlet.doPost()` lại đọc `req.getParameter("id")`. Do đó `idParam` luôn bị `null`, làm Servlet đi vào nhánh `packageService.create(...)` và ném lỗi `"Mã gói đã tồn tại"`.
- **Code sửa recommend (Không sửa trực tiếp vào file source):**
```jsp
<input type="hidden" id="package-id" name="id" value=""/>
```
