package com.demo.testng;

import com.demo.model.PetPackage;
import com.demo.model.User;
import com.demo.service.PackageService;
import com.demo.servlet.PackageServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class PackageServletTestNG {

    @Mock
    private PackageService packageService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private PackageServlet packageServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        packageServlet = new PackageServlet(packageService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_09: PackageServlet.doGet khi chưa đăng nhập -> redirect /login")
    public void testDoGet_Unauthenticated_RedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        packageServlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verify(packageService, never()).findAll();
    }

    @Test(groups = {"regression"}, description = "TC_NG_10: PackageServlet.doGet đã đăng nhập có keyword -> gọi search() & forward packages.jsp")
    public void testDoGet_AuthenticatedWithKeyword_CallsSearchAndForwards() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true));
        when(request.getParameter("keyword")).thenReturn("Mèo");
        when(packageService.search("Mèo")).thenReturn(Collections.emptyList());

        packageServlet.doGet(request, response);

        verify(packageService).search("Mèo");
        verify(request).setAttribute(eq("keyword"), eq("Mèo"));
        verify(request).getRequestDispatcher("/WEB-INF/views/packages.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_11: PackageServlet.doPost khi chưa đăng nhập -> phải redirect /login và không thay đổi dữ liệu (BR-PKG-01)")
    public void testDoPost_Unauthenticated_MustRedirectAndNotModifyData() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        packageServlet.doPost(request, response);

        verify(packageService, never()).delete(anyInt());
        verify(response).sendRedirect("/login");
    }

    @Test(groups = {"regression"}, description = "TC_NG_12: PackageServlet.doPost đã đăng nhập tạo mới gói hợp lệ -> gọi create() & forward packages.jsp")
    public void testDoPost_AuthenticatedCreate_CallsCreateAndForwards() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true));
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("PK-010");
        when(request.getParameter("name")).thenReturn("Gói Mới");
        when(request.getParameter("basePrice")).thenReturn("250000");
        when(request.getParameter("dailySlots")).thenReturn("10");
        when(request.getParameter("petType")).thenReturn("Chó");
        when(packageService.create("PK-010", "Gói Mới", 250000, 10, "Chó"))
                .thenReturn(new PetPackage(6, "PK-010", "Gói Mới", 250000, 10, "Chó"));

        packageServlet.doPost(request, response);

        verify(packageService).create("PK-010", "Gói Mới", 250000, 10, "Chó");
        verify(request).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(request, response);
    }
}
