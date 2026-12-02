<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    boolean isEdit = "edit".equals(request.getAttribute("mode"));
    request.setAttribute("activeNav", "skills");
    request.setAttribute("activeSide", "addskill");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title><%= isEdit ? "Edit Skill" : "Add New Skill" %> &mdash; SkillBridge</title>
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

      <div class="sb-card p-4 p-md-5">
        <div class="d-flex justify-content-between align-items-center mb-4">
          <div>
            <h3 class="fw-bold mb-1"><%= isEdit ? "Edit Your Skill" : "Add a New Skill" %></h3>
            <p class="text-secondary small mb-0">Specify whether you can teach this skill or want to learn it from a peer.</p>
          </div>
          <a href="${pageContext.request.contextPath}/skills?mine=1" class="btn btn-sm sb-btn-outline">Back to My Skills</a>
        </div>

        <form action="${pageContext.request.contextPath}/<%= isEdit ? "UpdateSkillServlet" : "AddSkillServlet" %>"
              method="post" class="needs-validation" novalidate>

          <c:if test="${mode == 'edit'}">
            <input type="hidden" name="skillId" value="${skill.skillId}">
          </c:if>

          <div class="mb-3">
            <label for="skillName" class="form-label fw-semibold">Skill Name</label>
            <input type="text" class="form-control" id="skillName" name="skillName"
                   value="<c:out value='${skill.skillName}'/>"
                   placeholder="e.g., Java Servlets & JDBC, React Hooks, Python Pandas" minlength="2" maxlength="100" required>
            <div class="invalid-feedback">Please enter a skill name (2-100 characters).</div>
          </div>

          <div class="mb-3">
            <label class="form-label fw-semibold d-block">Skill Type</label>
            <div class="row g-3">
              <div class="col-sm-6">
                <input type="radio" class="btn-check" name="skillType" id="typeTeach" value="TEACH"
                       ${empty skill.skillType || skill.skillType == 'TEACH' ? 'checked' : ''} required>
                <label class="btn btn-outline-primary w-100 p-3 text-start rounded-3" for="typeTeach">
                  <div class="fw-bold"><i class="bi bi-easel me-2"></i>TEACH (Offer Skill)</div>
                  <div class="small opacity-75">I know this skill and can mentor peers.</div>
                </label>
              </div>
              <div class="col-sm-6">
                <input type="radio" class="btn-check" name="skillType" id="typeLearn" value="LEARN"
                       ${skill.skillType == 'LEARN' ? 'checked' : ''} required>
                <label class="btn btn-outline-secondary w-100 p-3 text-start rounded-3" for="typeLearn">
                  <div class="fw-bold"><i class="bi bi-lightbulb me-2"></i>LEARN (Request Skill)</div>
                  <div class="small opacity-75">I want to learn this skill from a peer.</div>
                </label>
              </div>
            </div>
          </div>

          <div class="mb-4">
            <label for="skillDesc" class="form-label fw-semibold">Description &amp; Topics Covered</label>
            <textarea class="form-control" id="skillDesc" name="description" rows="4"
                      minlength="5" maxlength="1000" required
                      placeholder="Describe your experience level, topics you cover or want help with, and preferred timings..."><c:out value="${skill.description}"/></textarea>
            <div class="invalid-feedback">Please provide a description (5 to 1000 characters).</div>
          </div>

          <div class="d-flex gap-2">
            <button type="submit" class="btn sb-btn-primary px-4 py-2">
              <i class="bi bi-check2-circle me-1"></i><%= isEdit ? "Update Skill" : "Save Skill" %>
            </button>
            <a href="${pageContext.request.contextPath}/skills?mine=1" class="btn sb-btn-outline px-4 py-2">Cancel</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
