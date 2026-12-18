package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công với dữ liệu động theo timestamp")
    void register_ValidDynamicUser_RedirectsToLoginWithSuccessMsg() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        String username = "user_" + suffix;
        String email = "user_" + suffix + "@example.com";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass123", "Pass123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login?registered=true"));

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.getSuccessMessage().contains("thành công"));
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi mật khẩu xác nhận không khớp")
    void register_MismatchedConfirmPassword_ShowsErrorOnRegisterPage() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("fail_" + suffix, "fail_" + suffix + "@example.com", "Pass123", "Wrong456");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("không khớp"));
    }
}
