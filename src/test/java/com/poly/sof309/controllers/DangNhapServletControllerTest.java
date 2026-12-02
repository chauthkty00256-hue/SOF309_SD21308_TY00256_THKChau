package com.poly.sof309.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.controller.DangNhapServlet;
import org.example.controller.MockTestEnvironment;
import org.example.util.JPAUtil;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.*;

/**
 * [Y3] Unit/Controller Test cho DangNhapServlet đặt tại com.poly.sof309.controllers
 * (khớp cấu trúc thư mục quy chuẩn và lệnh nghiệm thu mvn test -Dtest=*ControllerTest):
 * - Sử dụng Mockito giả lập HttpServletRequest, HttpServletResponse, HttpSession.
 * - Kiểm thử tham số hóa với @ParameterizedTest + @CsvSource.
 * - Kiểm thử ngoại lệ với assertThrows() và giới hạn thời gian với @Timeout.
 */
class DangNhapServletControllerTest {

    private static final AtomicInteger IP_SEQ = new AtomicInteger(10);
    private final DangNhapServlet servlet = new DangNhapServlet();

    @BeforeAll
    static void enableMockMode() {
        MockTestEnvironment.initIsolatedMockDb();
        // Khởi tạo sẵn H2 + Hibernate EntityManagerFactory trước khi đếm @Timeout(5s) của từng ca test
        JPAUtil.getEntityManager().close();
    }

    private String nextTestIp() {
        return "127.0.1." + IP_SEQ.incrementAndGet();
    }

    @ParameterizedTest(name = "[{index}] email={0} -> expectedSuccess={2}, expectedRole={3}")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @CsvSource({
            "khach1@vsport.vn, 123456, true, 3",
            "khach2@vsport.vn, 123456, true, 3",
            "manager1@vsport.vn, 123456, true, 2",
            "staff1@vsport.vn, 123456, true, 4",
            "admin@vsport.vn, 123456, true, 1",
            "khach1@vsport.vn, sai_mat_khau, false, 0",
            "khongtontai@vsport.vn, 123456, false, 0",
            "'', 123456, false, 0",
            "khach1@vsport.vn, '', false, 0"
    })
    @DisplayName("TC_AUTH_01..07 | POST /dangnhap AJAX: kiểm thử tham số hóa @CsvSource cho 4 vai trò và dữ liệu sai")
    void doPost_ajaxLoginParameterized(String username, String password, boolean expectedSuccess, int expectedRole)
            throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);

        StringWriter bodyWriter = new StringWriter();
        when(resp.getWriter()).thenReturn(new PrintWriter(bodyWriter, true));

        when(req.getMethod()).thenReturn("POST");
        when(req.getContextPath()).thenReturn("");
        when(req.getServletPath()).thenReturn("/dangnhap");
        when(req.getRemoteAddr()).thenReturn(nextTestIp());
        when(req.getHeader("X-Requested-With")).thenReturn("XMLHttpRequest");
        when(req.getHeader("User-Agent")).thenReturn("JUnit5-ControllerTest");
        when(req.getParameter("loginMethod")).thenReturn("account");
        when(req.getParameter("username")).thenReturn(username);
        when(req.getParameter("password")).thenReturn(password);
        when(req.getSession(false)).thenReturn(null);
        when(req.getSession(true)).thenReturn(session);

        servlet.service(req, resp);

        String json = bodyWriter.toString();
        verify(resp).setContentType("application/json;charset=UTF-8");
        if (expectedSuccess) {
            assertTrue(json.contains("\"success\": true"),
                    "Kỳ vọng đăng nhập thành công cho " + username + ", thực tế: " + json);
            assertTrue(json.contains("\"redirectUrl\""),
                    "Phản hồi thành công phải chứa redirectUrl, thực tế: " + json);
            verify(session).setAttribute(eq("roleId"), eq(expectedRole));
            verify(session).setAttribute(eq("user"), notNull());
        } else {
            assertTrue(json.contains("\"success\": false"),
                    "Kỳ vọng đăng nhập thất bại cho " + username + ", thực tế: " + json);
            verify(session, never()).setAttribute(eq("user"), any());
        }
    }

    @ParameterizedTest(name = "[{index}] phone={0} -> expectedSuccess={2}")
    @CsvSource({
            "0901000003, 123456, true",
            "+84901000003, 123456, true",
            "0901000003, wrongpass, false",
            "0999888777, 123456, false",
            "abc_invalid_phone, 123456, false"
    })
    @DisplayName("TC_AUTH_03, TC_AUTH_06 | POST /dangnhap AJAX theo SĐT: chuẩn hóa VN (0/+84) và xác thực BCrypt")
    void doPost_phoneLoginParameterized(String rawPhone, String password, boolean expectedSuccess) throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);

        StringWriter bodyWriter = new StringWriter();
        when(resp.getWriter()).thenReturn(new PrintWriter(bodyWriter, true));

        when(req.getMethod()).thenReturn("POST");
        when(req.getContextPath()).thenReturn("");
        when(req.getServletPath()).thenReturn("/dangnhap");
        when(req.getRemoteAddr()).thenReturn(nextTestIp());
        when(req.getHeader("X-Requested-With")).thenReturn("XMLHttpRequest");
        when(req.getParameter("loginMethod")).thenReturn("phone");
        when(req.getParameter("phone")).thenReturn(rawPhone);
        when(req.getParameter("password")).thenReturn(password);
        when(req.getSession(false)).thenReturn(null);
        when(req.getSession(true)).thenReturn(session);

        servlet.service(req, resp);

        String json = bodyWriter.toString();
        if (expectedSuccess) {
            assertTrue(json.contains("\"success\": true"),
                    "Kỳ vọng đăng nhập SĐT thành công cho " + rawPhone + ", thực tế: " + json);
        } else {
            assertTrue(json.contains("\"success\": false"),
                    "Kỳ vọng đăng nhập SĐT thất bại cho " + rawPhone + ", thực tế: " + json);
        }
    }

    @ParameterizedTest(name = "[{index}] redirect={0} -> preserved={1}")
    @CsvSource({
            "/customer/dat-san, true",
            "/customer/gio-hang, true",
            "//evil.example.com, false",
            "https://evil.example.com/phish, false"
    })
    @DisplayName("TC_AUTH_09 | GET /dangnhap: lọc tham số redirect để chặn lỗ hổng Open-Redirect")
    void doGet_sanitizesRedirectUrl(String rawRedirect, boolean expectedPreserved) throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getMethod()).thenReturn("GET");
        when(req.getContextPath()).thenReturn("");
        when(req.getServletPath()).thenReturn("/dangnhap");
        when(req.getParameter("redirect")).thenReturn(rawRedirect);
        when(req.getSession(false)).thenReturn(null);

        servlet.service(req, resp);

        if (expectedPreserved) {
            verify(resp).sendRedirect(argThat(url -> url.contains("notice=loginRequired") && url.contains("redirect=")));
        } else {
            verify(resp).sendRedirect("/index.jsp?auth=login");
        }
    }

    @Test
    @DisplayName("TC_AUTH_10 | GET /dangnhap?action=logout chuyển hướng sang /logout")
    void doGet_logoutActionRedirectsToLogout() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getMethod()).thenReturn("GET");
        when(req.getContextPath()).thenReturn("");
        when(req.getParameter("action")).thenReturn("logout");

        servlet.service(req, resp);

        verify(resp).sendRedirect("/logout");
    }

    @Test
    @DisplayName("assertThrows: gọi service với request hoặc response null phải ném ngoại lệ")
    void doGetAndDoPost_nullRequestThrowsException() {
        HttpServletResponse resp = mock(HttpServletResponse.class);
        assertThrows(jakarta.servlet.ServletException.class, () -> servlet.service(null, resp),
                "Truyền HttpServletRequest null vào HttpServlet.service() phải ném ServletException");

        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getMethod()).thenReturn("POST");
        when(req.getServletPath()).thenReturn("/dangnhap");
        when(req.getHeader("X-Requested-With")).thenReturn("XMLHttpRequest");
        when(req.getParameter("username")).thenReturn("");
        when(req.getParameter("password")).thenReturn("");
        assertThrows(jakarta.servlet.ServletException.class, () -> servlet.service(req, null),
                "Truyền HttpServletResponse null vào HttpServlet.service() phải ném ServletException");
    }
}
