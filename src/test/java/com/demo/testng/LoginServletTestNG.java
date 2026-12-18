package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private LoginServlet loginServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        loginServlet = new LoginServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập -> forward login.jsp")
    public void testDoGet_NotLoggedIn_ForwardsToLoginJsp() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        loginServlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập -> redirect /packages")
    public void testDoGet_AlreadyLoggedIn_RedirectsToPackages() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true));

        loginServlet.doGet(request, response);

        verify(response).sendRedirect("/packages");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_03: LoginServlet.doPost đăng nhập thành công -> lưu session & redirect /packages")
    public void testDoPost_ValidCredentials_SetsSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        loginServlet.doPost(request, response);

        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/packages");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost sai thông tin hoặc tài khoản bị khóa -> gán error & forward login.jsp")
    public void testDoPost_InvalidOrLocked_SetsErrorAndForwards() throws Exception {
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), eq("Tài khoản đã bị khóa"));
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }
}
