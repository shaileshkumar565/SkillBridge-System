<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="com.skillbridge.util.ServletUtil" %>
<%
    if (ServletUtil.getLoggedInStudent(request) != null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }
    ServletUtil.consumeFlash(request);
    request.setAttribute("activeNav", "login");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Student Login &mdash; SkillBridge</title>
  <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jspf" %>

<div class="sb-auth-wrapper">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-4">
        <div class="sb-card p-4 p-md-5 border-0 shadow-lg">
          <div class="text-center mb-4">
            <img src="${pageContext.request.contextPath}/images/skillbridge-logo.svg" alt="SkillBridge" width="48" height="48" class="mb-2">
            <h3 class="fw-bold mb-1">Welcome Back</h3>
            <p class="text-secondary small mb-0">Sign in to your SkillBridge student account</p>
          </div>

          <%@ include file="/WEB-INF/includes/alerts.jspf" %>

          <form action="${pageContext.request.contextPath}/LoginServlet" method="post" class="needs-validation" novalidate>
            <div class="mb-3">
              <label for="loginEmail" class="form-label fw-semibold">Email Address</label>
              <input type="email" class="form-control" id="loginEmail" name="email"
                     value="<c:out value='${requestScope.valEmail}'/>"
                     placeholder="student@college.edu" required>
              <div class="invalid-feedback">Please enter your registered email.</div>
            </div>

            <div class="mb-4">
              <label for="loginPassword" class="form-label fw-semibold">Password</label>
              <div class="input-group">
                <input type="password" class="form-control" id="loginPassword" name="password"
                       placeholder="Enter password" required>
                <button class="btn btn-outline-secondary" type="button" data-toggle-password="loginPassword" aria-label="Toggle password">
                  <i class="bi bi-eye"></i>
                </button>
              </div>
              <div class="invalid-feedback">Please enter your password.</div>
            </div>

            <button type="submit" class="btn sb-btn-primary w-100 py-2 fs-6">
              <i class="bi bi-box-arrow-in-right me-2"></i>Login
            </button>
          </form>

          <div class="mt-4 p-3 rounded-3 border bg-light small">
            <div class="fw-bold text-dark mb-1"><i class="bi bi-info-circle text-primary me-1"></i>Demo Student Account</div>
            <div class="text-secondary mb-2"><code>aarav.sharma@college.edu</code> / <code>Student@123</code></div>
            <button type="button" class="btn btn-sm btn-outline-primary w-100"
                    onclick="fillDemoStudent('aarav.sharma@college.edu', 'Student@123')">
              Fill Demo Credentials
            </button>
          </div>

          <p class="text-center small text-secondary mt-4 mb-0">
            Don&apos;t have an account?
            <a href="${pageContext.request.contextPath}/register.jsp" class="fw-bold text-primary text-decoration-none">Register here</a>
          </p>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
