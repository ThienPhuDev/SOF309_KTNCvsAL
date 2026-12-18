package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản active hợp lệ")
    void login_ValidActiveUser_ReturnsUser() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai mật khẩu hoặc tài khoản rỗng")
    void login_WrongPasswordOrEmpty_ReturnsNull() {
        assertNull(authService.login("admin", "WrongPass1"));
        assertNull(authService.login("   ", "Admin123"));
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", ""));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void login_LockedUser_ThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertTrue(ex.getMessage().contains("khóa"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ab123", "a1 b2c3", "123456", "abcdef", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa1"})
    @DisplayName("TC_JU_04: Kiểm tra biên và negative mật khẩu không hợp lệ (BR-AUTH-02)")
    void isValidPassword_InvalidPasswords_ReturnsFalse(String invalidPassword) {
        assertFalse(authService.isValidPassword(invalidPassword));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc123", "Abcdef12345678901234567890123456"})
    @DisplayName("TC_JU_05: Kiểm tra giá trị biên mật khẩu hợp lệ (6 và 32 ký tự)")
    void isValidPassword_BoundaryValidPasswords_ReturnsTrue(String validPassword) {
        assertTrue(authService.isValidPassword(validPassword));
    }

    @Test
    @DisplayName("TC_JU_06: Đăng ký tài khoản mới thành công và chặn trùng username/email")
    void register_ValidAndDuplicate_WorksAccordingToSpec() {
        User created = authService.register("new_staff01", "newstaff01@example.com", "Staff123", "Staff123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        assertThrows(IllegalArgumentException.class,
                () -> authService.register("new_staff01", "other@example.com", "Staff123", "Staff123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("other_user", "newstaff01@example.com", "Staff123", "Staff123"));
    }

    @Test
    @DisplayName("TC_JU_07: Đăng ký thất bại khi username sai định dạng hoặc confirmPassword không khớp")
    void register_InvalidUsernameOrMismatchConfirm_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ab", "valid@example.com", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_user", "valid@example.com", "Pass123", "Pass456"));
    }
}
