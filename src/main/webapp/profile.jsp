<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("profileStudent") == null) {
        response.sendRedirect(request.getContextPath() + "/profile");
        return;
    }
    request.setAttribute("activeNav", "profile");
    request.setAttribute("activeSide", "profile");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>My Profile &mdash; SkillBridge</title>
  <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jspf" %>

<div class="container py-4">
  <div class="row g-4">
    <div class="col-lg-3">
      <%@ include file="/WEB-INF/includes/sidebar.jspf" %>
    </div>

    <div class="col-lg-9">
      <%@ include file="/WEB-INF/includes/alerts.jspf" %>

      <!-- Profile Banner -->
      <div class="sb-card p-4 mb-4">
        <div class="d-flex flex-wrap align-items-center gap-3">
          <div class="sb-avatar sb-avatar-lg"><c:out value="${profileStudent.initials}"/></div>
          <div>
            <h3 class="fw-bold mb-1"><c:out value="${profileStudent.fullName}"/></h3>
            <div class="text-secondary small">
              <i class="bi bi-envelope me-1"></i><c:out value="${profileStudent.email}"/> &bull;
              <i class="bi bi-book ms-2 me-1"></i><c:out value="${profileStudent.course}"/> (Semester <c:out value="${profileStudent.semester}"/>)
            </div>
          </div>
        </div>
      </div>

      <div class="row g-4">
        <!-- Edit Profile Form -->
        <div class="col-md-7">
          <div class="sb-card p-4 h-100">
            <h5 class="fw-bold mb-3"><i class="bi bi-pencil-square text-primary me-2"></i>Update Profile Information</h5>
            <form action="${pageContext.request.contextPath}/ProfileServlet" method="post" class="needs-validation" novalidate>
              <input type="hidden" name="action" value="updateProfile">

              <div class="mb-3">
                <label for="profName" class="form-label fw-semibold">Full Name</label>
                <input type="text" class="form-control" id="profName" name="fullName"
                       value="<c:out value='${profileStudent.fullName}'/>" minlength="2" maxlength="100" required>
              </div>

              <div class="mb-3">
                <label for="profEmail" class="form-label fw-semibold">Email Address</label>
                <input type="email" class="form-control" id="profEmail" name="email"
                       value="<c:out value='${profileStudent.email}'/>" maxlength="150" required>
              </div>

              <div class="row g-3 mb-4">
                <div class="col-sm-7">
                  <label for="profCourse" class="form-label fw-semibold">Course / Branch</label>
                  <input type="text" class="form-control" id="profCourse" name="course"
                         value="<c:out value='${profileStudent.course}'/>" maxlength="100" required>
                </div>
                <div class="col-sm-5">
                  <label for="profSem" class="form-label fw-semibold">Semester</label>
                  <select class="form-select" id="profSem" name="semester" required>
                    <c:forEach var="sem" begin="1" end="8">
                      <option value="${sem}" ${profileStudent.semester == sem ? 'selected' : ''}>Semester ${sem}</option>
                    </c:forEach>
                  </select>
                </div>
              </div>

              <button type="submit" class="btn sb-btn-primary px-4">
                <i class="bi bi-save me-1"></i>Save Changes
              </button>
            </form>
          </div>
        </div>

        <!-- Change Password Form -->
        <div class="col-md-5">
          <div class="sb-card p-4 h-100">
            <h5 class="fw-bold mb-3"><i class="bi bi-shield-lock text-primary me-2"></i>Change Password</h5>
            <form action="${pageContext.request.contextPath}/ProfileServlet" method="post" class="needs-validation" novalidate>
              <input type="hidden" name="action" value="changePassword">

              <div class="mb-3">
                <label for="currPass" class="form-label fw-semibold">Current Password</label>
                <input type="password" class="form-control" id="currPass" name="currentPassword" required>
              </div>

              <div class="mb-3">
                <label for="newPass" class="form-label fw-semibold">New Password</label>
                <input type="password" class="form-control" id="newPass" name="newPassword" minlength="6" maxlength="72" required>
              </div>

              <div class="mb-4">
                <label for="confPass" class="form-label fw-semibold">Confirm New Password</label>
                <input type="password" class="form-control" id="confPass" name="confirmPassword" minlength="6" maxlength="72" required>
              </div>

              <button type="submit" class="btn sb-btn-outline w-100">
                <i class="bi bi-key me-1"></i>Update Password
              </button>
            </form>
          </div>
        </div>
      </div>

      <!-- Personal Skill Information -->
      <div class="sb-card p-4 mt-4">
        <div class="d-flex justify-content-between align-items-center mb-3">
          <h5 class="fw-bold mb-0"><i class="bi bi-stars text-primary me-2"></i>Your Personal Skills</h5>
          <a href="${pageContext.request.contextPath}/add-skill" class="btn btn-sm sb-btn-primary">
            <i class="bi bi-plus-lg me-1"></i>Add Skill
          </a>
        </div>
        <c:choose>
          <c:when test="${empty mySkills}">
            <p class="text-secondary small mb-0">No skills added yet.</p>
          </c:when>
          <c:otherwise>
          <div class="row g-3">
            <c:forEach var="sk" items="${mySkills}">
              <div class="col-md-6">
                <div class="border rounded-3 p-3 d-flex justify-content-between align-items-start gap-2 h-100">
                  <div>
                    <span class="${sk.skillType == 'TEACH' ? 'sb-badge-teach' : 'sb-badge-learn'} mb-2 d-inline-block">
                      <c:out value="${sk.skillType}"/>
                    </span>
                    <div class="fw-bold"><c:out value="${sk.skillName}"/></div>
                    <div class="small text-secondary mt-1"><c:out value="${sk.description}"/></div>
                  </div>
                  <div class="d-flex gap-1">
                    <a href="${pageContext.request.contextPath}/update-skill?id=${sk.skillId}" class="btn btn-sm btn-light border" title="Edit">
                      <i class="bi bi-pencil"></i>
                    </a>
                  </div>
                </div>
              </div>
            </c:forEach>
          </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
