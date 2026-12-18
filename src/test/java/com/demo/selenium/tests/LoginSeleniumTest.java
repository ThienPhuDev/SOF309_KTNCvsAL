package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin -> chuyển hướng /packages")
    void login_ValidAdmin_RedirectsToPackages() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));

        PackagesPage packagesPage = new PackagesPage(driver);
        assertTrue(packagesPage.isWelcomeDisplayed());
        assertTrue(packagesPage.getWelcomeText().contains("admin"));
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại với tài khoản bị khóa locked/Locked123")
    void login_LockedAccount_ShowsLockedError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("khóa"));
    }

    @Test
    @DisplayName("TC_SE_05: Đăng xuất từ /packages -> chuyển hướng về /login")
    void logout_FromPackages_RedirectsToLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("staff", "Staff123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));

        PackagesPage packagesPage = new PackagesPage(driver);
        packagesPage.logout();

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
