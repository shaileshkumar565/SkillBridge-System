<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="com.skillbridge.util.ServletUtil" %>
<%
    if (ServletUtil.getLoggedInStudent(request) != null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }
    request.setAttribute("activeNav", "register");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Student Registration &mdash; SkillBridge</title>
  <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jspf" %>

<div class="sb-auth-wrapper">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-7 col-lg-5">
        <div class="sb-card p-4 p-md-5 border-0 shadow-lg">
          <div class="text-center mb-4">
            <img src="${pageContext.request.contextPath}/images/skillbridge-logo.svg" alt="SkillBridge" width="48" height="48" class="mb-2">
            <h3 class="fw-bold mb-1">Create Student Account</h3>
            <p class="text-secondary small mb-0">Join SkillBridge to teach your strengths and learn from peers</p>
          </div>

          <%@ include file="/WEB-INF/includes/alerts.jspf" %>

          <form action="${pageContext.request.contextPath}/RegisterServlet" method="post" class="needs-validation" novalidate>
            <div class="mb-3">
              <label for="regFullName" class="form-label fw-semibold">Full Name</label>
              <input type="text" class="form-control" id="regFullName" name="fullName"
                     value="<c:out value='${requestScope.valFullName}'/>"
                     placeholder="e.g., Aarav Sharma" minlength="2" maxlength="100" required>
              <div class="invalid-feedback">Please enter your full name.</div>
            </div>

            <div class="mb-3">
              <label for="regEmail" class="form-label fw-semibold">College Email</label>
              <input type="email" class="form-control" id="regEmail" name="email"
                     value="<c:out value='${requestScope.valEmail}'/>"
                     placeholder="student@college.edu" maxlength="150" required>
              <div class="invalid-feedback">Please enter a valid email address.</div>
            </div>

            <div class="row g-3 mb-3">
              <div class="col-sm-7">
                <label for="regCourse" class="form-label fw-semibold">Course / Branch</label>
                <input type="text" class="form-control" id="regCourse" name="course"
                       value="<c:out value='${requestScope.valCourse}'/>"
                       placeholder="e.g., B.Tech CSE" maxlength="100" required>
                <div class="invalid-feedback">Please enter your course.</div>
              </div>
              <div class="col-sm-5">
                <label for="regSemester" class="form-label fw-semibold">Semester</label>
                <select class="form-select" id="regSemester" name="semester" required>
                  <option value="">Select</option>
                  <c:forEach var="sem" begin="1" end="8">
                    <option value="${sem}" ${requestScope.valSemester == sem.toString() ? 'selected' : ''}>Semester ${sem}</option>
                  </c:forEach>
                </select>
                <div class="invalid-feedback">Select semester.</div>
              </div>
            </div>

            <div class="mb-3">
              <label for="regPassword" class="form-label fw-semibold">Password</label>
              <div class="input-group">
                <input type="password" class="form-control" id="regPassword" name="password"
                       placeholder="Minimum 6 characters" minlength="6" maxlength="72" required>
                <button class="btn btn-outline-secondary" type="button" data-toggle-password="regPassword" aria-label="Toggle password">
                  <i class="bi bi-eye"></i>
                </button>
              </div>
              <div class="form-text">Stored securely with BCrypt encryption.</div>
            </div>

            <div class="mb-4">
              <label for="regConfirmPassword" class="form-label fw-semibold">Confirm Password</label>
              <input type="password" class="form-control" id="regConfirmPassword" name="confirmPassword"
                     placeholder="Re-enter password" minlength="6" maxlength="72" required>
            </div>

            <button type="submit" class="btn sb-btn-primary w-100 py-2 fs-6">
              <i class="bi bi-person-check me-2"></i>Create Account
            </button>
          </form>

          <p class="text-center small text-secondary mt-4 mb-0">
            Already registered?
            <a href="${pageContext.request.contextPath}/login.jsp" class="fw-bold text-primary text-decoration-none">Sign in here</a>
          </p>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
