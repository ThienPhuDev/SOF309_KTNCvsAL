package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PackageSeleniumTest extends BaseSeleniumTest {

    private PackagesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));
        return new PackagesPage(driver);
    }

    @Test
    @DisplayName("TC_SE_06: Truy cập /packages khi chưa đăng nhập -> tự động chuyển hướng /login")
    void accessPackages_Unauthenticated_RedirectsToLogin() {
        PackagesPage packagesPage = new PackagesPage(driver);
        packagesPage.open(BASE_URL);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    @DisplayName("TC_SE_07: Tạo mới gói Spa với mã động PK-<6 số cuối timestamp>")
    void createPackage_DynamicCode_AppearsInTable() {
        PackagesPage packagesPage = loginAsAdmin();
        String dynamicCode = "PK-" + String.format("%06d", System.currentTimeMillis() % 1_000_000);

        packagesPage.fillFormAndSave(dynamicCode, "Tắm Tinh Dầu", "350000", "8", "Chó & Mèo");

        assertTrue(packagesPage.getSuccessMessage().contains("thành công"));
        assertTrue(packagesPage.hasPackageCode(dynamicCode));
    }

    @Test
    @DisplayName("TC_SE_08: Tìm kiếm gói Spa theo từ khóa PK-001")
    void searchPackage_ByKeyword_FiltersTable() {
        PackagesPage packagesPage = loginAsAdmin();
        packagesPage.search("PK-001");

        assertTrue(packagesPage.hasPackageCode("PK-001"));
        assertEquals(1, packagesPage.getRowCount());
    }

    @Test
    @DisplayName("TC_SE_09: Sửa gói Spa (#btn-edit -> đổi tên -> #btn-save) phải cập nhật đúng bản ghi (BR-PKG-07)")
    void editPackage_UpdateName_UpdatesExistingRecord() {
        PackagesPage packagesPage = loginAsAdmin();
        String dynamicCode = "PK-" + String.format("%06d", System.currentTimeMillis() % 1_000_000);
        packagesPage.fillFormAndSave(dynamicCode, "Gói Ban Đầu", "200000", "5", "Chó");
        assertTrue(packagesPage.hasPackageCode(dynamicCode));

        packagesPage.clickEditByCode(dynamicCode);
        String updatedName = "Gói Đã Cập Nhật";
        packagesPage.updateNameAndSave(updatedName);

        assertFalse(packagesPage.isErrorMessagePresent(),
                "Không được báo lỗi trùng mã khi đang Sửa gói (Bug #3: hidden input name='packageId' thay vì 'id')");
        assertEquals(updatedName, packagesPage.getPackageNameByCode(dynamicCode));
    }

    @Test
    @DisplayName("TC_SE_10: Xóa gói Spa vừa tạo (#btn-delete) -> biến mất khỏi bảng")
    void deletePackage_DynamicPackage_RemovesFromTable() {
        PackagesPage packagesPage = loginAsAdmin();
        String dynamicCode = "PK-" + String.format("%06d", (System.currentTimeMillis() + 17) % 1_000_000);
        packagesPage.fillFormAndSave(dynamicCode, "Gói Sẽ Xóa", "180000", "4", "Mèo");
        assertTrue(packagesPage.hasPackageCode(dynamicCode));

        packagesPage.clickDeleteByCode(dynamicCode);

        assertTrue(packagesPage.getSuccessMessage().contains("xóa"));
        assertFalse(packagesPage.hasPackageCode(dynamicCode));
    }
}
