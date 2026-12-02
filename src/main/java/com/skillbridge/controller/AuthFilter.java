package com.skillbridge.controller;

import com.skillbridge.util.ServletUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Protects authenticated student routes and prevents cached access after logout.
 */
@WebFilter(urlPatterns = {
    "/dashboard", "/DashboardServlet", "/dashboard.jsp",
    "/profile", "/ProfileServlet", "/profile.jsp",
    "/add-skill", "/AddSkillServlet", "/add-skill.jsp",
    "/update-skill", "/UpdateSkillServlet",
    "/delete-skill", "/DeleteSkillServlet",
    "/send-request", "/SendRequestServlet",
    "/manage-request", "/ManageRequestServlet", "/my-requests", "/my-requests.jsp",
    "/student-details", "/StudentDetailsServlet", "/student-details.jsp"
})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (ServletUtil.getLoggedInStudent(req) == null) {
            ServletUtil.setFlash(req, "warning", "Please log in to access your SkillBridge workspace.");
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        ServletUtil.setNoCache(resp);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
