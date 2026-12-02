<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("featuredSkills") == null) {
        request.getRequestDispatcher("/home").forward(request, response);
        return;
    }
    request.setAttribute("activeNav", "home");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>SkillBridge &mdash; Share Your Skills, Learn Together.</title>
  <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jspf" %>

<!-- Hero Section -->
<section class="sb-hero py-5">
  <div class="container py-lg-4">
    <div class="row align-items-center gy-4">
      <div class="col-lg-7">
        <span class="badge rounded-pill px-3 py-2 mb-3" style="background:#ede9fe;color:#6d28d9;font-weight:700;">
          <i class="bi bi-mortarboard-fill me-1"></i> Peer-to-Peer Campus Learning Platform
        </span>
        <h1 class="display-4 fw-bold lh-sm mb-3">
          Share Your Skills,<br><span style="color:#2563eb;">Learn Together.</span>
        </h1>
        <p class="lead text-secondary mb-4" style="max-width: 600px;">
          SkillBridge connects college students who want to teach what they know with peers eager to learn new technical and creative skills&mdash;turning every campus into a collaborative learning community.
        </p>
        <div class="d-flex flex-wrap gap-3">
          <a href="${pageContext.request.contextPath}/${not empty sessionScope.student ? 'dashboard' : 'register.jsp'}"
             class="btn sb-btn-primary btn-lg px-4 py-3">
            <i class="bi bi-rocket-takeoff me-2"></i>Get Started
          </a>
          <a href="${pageContext.request.contextPath}/skills" class="btn sb-btn-outline btn-lg px-4 py-3">
            <i class="bi bi-compass me-2"></i>Explore Skills
          </a>
        </div>
        <div class="d-flex flex-wrap gap-4 mt-4 pt-2 text-secondary small fw-semibold">
          <div><span class="fs-5 fw-bold text-dark"><c:out value="${totalStudents}"/>+</span> Registered Students</div>
          <div><span class="fs-5 fw-bold text-dark"><c:out value="${totalSkills}"/>+</span> Listed Skills</div>
          <div><span class="fs-5 fw-bold text-dark"><c:out value="${totalExchanges}"/>+</span> Exchange Requests</div>
        </div>
      </div>

      <div class="col-lg-5">
        <div class="sb-card p-4 border-0 shadow-lg">
          <div class="d-flex justify-content-between align-items-center mb-3">
            <span class="fw-bold text-dark"><i class="bi bi-arrow-left-right text-primary me-2"></i>Live Exchange Flow</span>
            <span class="badge bg-success-subtle text-success rounded-pill px-3">Active Campus</span>
          </div>
          <div class="p-3 rounded-3 mb-3" style="background:#eff6ff;">
            <div class="d-flex align-items-center gap-2 mb-1">
              <span class="sb-badge-teach">TEACH</span>
              <span class="fw-bold small">Core Java &amp; JDBC</span>
            </div>
            <p class="small text-secondary mb-0">Student A lists Core Java as a skill they can teach peers.</p>
          </div>
          <div class="text-center text-primary my-1"><i class="bi bi-arrow-down-up fs-5"></i></div>
          <div class="p-3 rounded-3 mb-3" style="background:#f5f3ff;">
            <div class="d-flex align-items-center gap-2 mb-1">
              <span class="sb-badge-learn">REQUEST</span>
              <span class="fw-bold small">Peer Exchange Request</span>
            </div>
            <p class="small text-secondary mb-0">Student B sends an exchange request with a message and tracks approval in real time.</p>
          </div>
          <a href="${pageContext.request.contextPath}/skills" class="btn sb-btn-outline w-100 py-2">
            Browse Live Campus Skills <i class="bi bi-arrow-right ms-1"></i>
          </a>
        </div>
      </div>
    </div>
  </div>
</section>

<!-- How It Works -->
<section class="py-5">
  <div class="container">
    <div class="text-center mb-5">
      <span class="text-uppercase fw-bold small text-primary">Simple 3-Step Workflow</span>
      <h2 class="fw-bold mt-1">How SkillBridge Works</h2>
    </div>
    <div class="row g-4">
      <div class="col-md-4">
        <div class="sb-card sb-card-hover p-4 h-100">
          <div class="sb-stat-icon mb-3" style="background:#dbeafe;color:#2563eb;"><i class="bi bi-person-plus-fill"></i></div>
          <h5 class="fw-bold">1. Create Your Profile</h5>
          <p class="text-secondary mb-0">Register with your college course and semester, then list skills you can teach and skills you want to learn.</p>
        </div>
      </div>
      <div class="col-md-4">
        <div class="sb-card sb-card-hover p-4 h-100">
          <div class="sb-stat-icon mb-3" style="background:#ede9fe;color:#7c3aed;"><i class="bi bi-search-heart"></i></div>
          <h5 class="fw-bold">2. Discover Peers</h5>
          <p class="text-secondary mb-0">Search and filter campus skills by topic or type, inspect peer student profiles, and send personalized exchange requests.</p>
        </div>
      </div>
      <div class="col-md-4">
        <div class="sb-card sb-card-hover p-4 h-100">
          <div class="sb-stat-icon mb-3" style="background:#dcfce7;color:#15803d;"><i class="bi bi-check2-circle"></i></div>
          <h5 class="fw-bold">3. Accept &amp; Learn Together</h5>
          <p class="text-secondary mb-0">Accept or decline incoming requests, track live status updates from your dashboard, and grow together.</p>
        </div>
      </div>
    </div>
  </div>
</section>

<!-- Featured Skills from Database -->
<section class="py-5 bg-white border-top border-bottom">
  <div class="container">
    <div class="d-flex flex-wrap justify-content-between align-items-end mb-4 gap-2">
      <div>
        <span class="text-uppercase fw-bold small text-primary">Live From Database</span>
        <h2 class="fw-bold mb-0">Featured Skills Offered by Students</h2>
      </div>
      <a href="${pageContext.request.contextPath}/skills" class="btn sb-btn-outline px-3">
        View All Skills <i class="bi bi-arrow-right ms-1"></i>
      </a>
    </div>

    <c:choose>
      <c:when test="${empty featuredSkills}">
        <div class="sb-card p-4 text-center text-secondary">
          No skills listed yet. <a href="${pageContext.request.contextPath}/register.jsp">Register now</a> to add the first skill!
        </div>
      </c:when>
      <c:otherwise>
        <div class="row g-4">
          <c:forEach var="sk" items="${featuredSkills}">
            <div class="col-md-6 col-lg-4">
              <div class="sb-card sb-card-hover p-4 h-100 d-flex flex-column">
                <div class="d-flex justify-content-between align-items-center mb-3">
                  <span class="sb-badge-teach"><c:out value="${sk.skillType}"/></span>
                  <span class="small text-muted"><c:out value="${sk.studentCourse}"/> &bull; Sem <c:out value="${sk.studentSemester}"/></span>
                </div>
                <h5 class="fw-bold mb-2"><c:out value="${sk.skillName}"/></h5>
                <p class="text-secondary small flex-grow-1"><c:out value="${sk.description}"/></p>
                <div class="d-flex align-items-center justify-content-between pt-3 mt-2 border-top">
                  <div class="small fw-semibold text-dark">
                    <i class="bi bi-person-circle text-primary me-1"></i><c:out value="${sk.studentName}"/>
                  </div>
                  <c:url value="/skills" var="skillSearchUrl">
                    <c:param name="q" value="${sk.skillName}"/>
                  </c:url>
                  <a href="${skillSearchUrl}" class="small fw-bold text-primary text-decoration-none">
                    Connect <i class="bi bi-chevron-right"></i>
                  </a>
                </div>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</section>

<!-- Platform Benefits -->
<section class="py-5">
  <div class="container">
    <div class="text-center mb-4">
      <h2 class="fw-bold">Why Students Choose SkillBridge</h2>
      <p class="text-secondary">Designed for collaborative B.Tech &amp; college learning ecosystems.</p>
    </div>
    <div class="row g-4">
      <div class="col-md-3 col-sm-6">
        <div class="sb-card p-3 h-100">
          <i class="bi bi-shield-lock-fill text-primary fs-3"></i>
          <h6 class="fw-bold mt-2">Secure Accounts</h6>
          <p class="small text-secondary mb-0">BCrypt password hashing, prepared SQL statements, and session protection.</p>
        </div>
      </div>
      <div class="col-md-3 col-sm-6">
        <div class="sb-card p-3 h-100">
          <i class="bi bi-lightning-charge-fill text-warning fs-3"></i>
          <h6 class="fw-bold mt-2">Zero Cost Peer Help</h6>
          <p class="small text-secondary mb-0">Exchange knowledge directly with classmates without paid subscriptions.</p>
        </div>
      </div>
      <div class="col-md-3 col-sm-6">
        <div class="sb-card p-3 h-100">
          <i class="bi bi-kanban-fill text-success fs-3"></i>
          <h6 class="fw-bold mt-2">Organized Requests</h6>
          <p class="small text-secondary mb-0">Track PENDING, ACCEPTED, and REJECTED requests cleanly in one dashboard.</p>
        </div>
      </div>
      <div class="col-md-3 col-sm-6">
        <div class="sb-card p-3 h-100">
          <i class="bi bi-pc-display-horizontal text-purple fs-3" style="color:#7c3aed;"></i>
          <h6 class="fw-bold mt-2">Desktop Admin Control</h6>
          <p class="small text-secondary mb-0">Backed by a Java Swing administrator console sharing the same live database.</p>
        </div>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
