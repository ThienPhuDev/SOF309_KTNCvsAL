package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private RequestDispatcher dispatcher;

    private RegisterServlet registerServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        registerServlet = new RegisterServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: RegisterServlet.doGet -> forward register.jsp")
    public void testDoGet_ForwardsToRegisterJsp() throws Exception {
        registerServlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_06: RegisterServlet.doPost hợp lệ -> redirect /login?registered=true")
    public void testDoPost_ValidRegistration_RedirectsToLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("new_user01");
        when(request.getParameter("email")).thenReturn("newuser01@example.com");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("new_user01", "newuser01@example.com", "Pass123", "Pass123"))
                .thenReturn(new User(10, "new_user01", "newuser01@example.com", "Pass123", "USER", true));

        registerServlet.doPost(request, response);

        verify(response).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: RegisterServlet.doPost dữ liệu không hợp lệ -> gán error & forward register.jsp")
    public void testDoPost_InvalidInput_SetsErrorAndForwards() throws Exception {
        when(request.getParameter("username")).thenReturn("ab");
        when(request.getParameter("email")).thenReturn("bad-email");
        when(request.getParameter("password")).thenReturn("123");
        when(request.getParameter("confirmPassword")).thenReturn("123");
        when(authService.register("ab", "bad-email", "123", "123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập phải từ 3–20 ký tự"));

        registerServlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }
}
