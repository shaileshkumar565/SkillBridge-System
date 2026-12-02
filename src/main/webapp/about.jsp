<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    request.setAttribute("activeNav", "about");
    request.setAttribute("activeSide", "about");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>About SkillBridge &mdash; B.Tech CSE Project</title>
  <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jspf" %>

<div class="container py-5">
  <div class="row justify-content-center">
    <div class="col-lg-10">
      <div class="sb-card p-4 p-md-5 mb-4">
        <span class="badge rounded-pill px-3 py-2 mb-3" style="background:#dbeafe;color:#1d4ed8;font-weight:700;">
          B.Tech Computer Science &amp; Engineering Mini-Project
        </span>
        <h1 class="fw-bold mb-3">About SkillBridge System</h1>
        <p class="lead text-secondary">
          SkillBridge is a full-stack Student Skill Exchange Platform designed to help college students share technical knowledge, mentor juniors or classmates, and learn new skills through structured peer-to-peer exchanges.
        </p>

        <hr class="my-4">

        <div class="row g-4">
          <div class="col-md-6">
            <h5 class="fw-bold"><i class="bi bi-bullseye text-primary me-2"></i>Project Objectives</h5>
            <ul class="text-secondary">
              <li>Enable students to publish skills they can <strong>TEACH</strong> or want to <strong>LEARN</strong>.</li>
              <li>Provide real-time search and filtering across student skills and profiles.</li>
              <li>Implement an end-to-end exchange request workflow (<code>PENDING</code>, <code>ACCEPTED</code>, <code>REJECTED</code>).</li>
              <li>Give administrators a dedicated <strong>Java Swing Desktop Console</strong> connected to the same MySQL/MariaDB database.</li>
            </ul>
          </div>

          <div class="col-md-6">
            <h5 class="fw-bold"><i class="bi bi-layers-fill text-primary me-2"></i>MVC Architecture &amp; Tech Stack</h5>
            <ul class="text-secondary">
              <li><strong>Frontend:</strong> JSP, JSTL, HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js</li>
              <li><strong>Controller:</strong> Java Servlets + Session Authentication Filter</li>
              <li><strong>Model &amp; DAO:</strong> POJOs + PreparedStatement JDBC DAOs</li>
              <li><strong>Security:</strong> BCrypt Password Hashing + Role-Based Access Control</li>
              <li><strong>Database &amp; Server:</strong> MySQL / MariaDB (<code>skillbridge_db</code>) &amp; Apache Tomcat 9</li>
              <li><strong>Admin App:</strong> Java Swing Desktop GUI with <code>JTable</code> management</li>
            </ul>
          </div>
        </div>
      </div>

      <div class="sb-card p-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
        <div>
          <h5 class="fw-bold mb-1">Ready to start learning together?</h5>
          <p class="text-secondary mb-0">Browse skills offered by students or open your dashboard.</p>
        </div>
        <div class="d-flex gap-2">
          <a href="${pageContext.request.contextPath}/skills" class="btn sb-btn-outline px-4">Explore Skills</a>
          <a href="${pageContext.request.contextPath}/${not empty sessionScope.student ? 'dashboard' : 'register.jsp'}" class="btn sb-btn-primary px-4">
            ${not empty sessionScope.student ? 'Go to Dashboard' : 'Register Now'}
          </a>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
