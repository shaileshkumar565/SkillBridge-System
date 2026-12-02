<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("teachCount") == null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }
    request.setAttribute("activeNav", "dashboard");
    request.setAttribute("activeSide", "dashboard");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Dashboard &mdash; SkillBridge</title>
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

      <!-- Welcome Header -->
      <div class="sb-card p-4 mb-4 border-0" style="background: linear-gradient(135deg, #1e3a8a 0%, #5b21b6 100%); color: #fff;">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
          <div>
            <span class="badge bg-white bg-opacity-25 text-white mb-2">
              <c:out value="${sessionScope.student.course}"/> &bull; Semester <c:out value="${sessionScope.student.semester}"/>
            </span>
            <h2 class="fw-bold mb-1">Welcome back, <c:out value="${sessionScope.student.fullName}"/>!</h2>
            <p class="mb-0 text-white-50">Manage your peer teaching offers, learning goals, and exchange requests.</p>
          </div>
          <div class="d-flex flex-wrap gap-2">
            <a href="${pageContext.request.contextPath}/add-skill" class="btn btn-light fw-bold text-primary">
              <i class="bi bi-plus-circle me-1"></i>Add Skill
            </a>
            <a href="${pageContext.request.contextPath}/skills" class="btn btn-outline-light fw-semibold">
              <i class="bi bi-search me-1"></i>Find Peers
            </a>
          </div>
        </div>
      </div>

      <!-- Summary Stat Cards (Live DB Counts) -->
      <div class="row g-3 mb-4">
        <div class="col-sm-6 col-xl-3">
          <div class="sb-stat-card h-100">
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small fw-semibold text-secondary">Skills Offered</span>
              <span class="sb-stat-icon" style="background:#dbeafe;color:#2563eb;"><i class="bi bi-easel-fill"></i></span>
            </div>
            <div class="fs-2 fw-bold"><c:out value="${teachCount}"/></div>
            <div class="small text-muted">Available for peers</div>
          </div>
        </div>

        <div class="col-sm-6 col-xl-3">
          <div class="sb-stat-card h-100">
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small fw-semibold text-secondary">Skills Wanted</span>
              <span class="sb-stat-icon" style="background:#ede9fe;color:#7c3aed;"><i class="bi bi-lightbulb-fill"></i></span>
            </div>
            <div class="fs-2 fw-bold"><c:out value="${learnCount}"/></div>
            <div class="small text-muted">Active learning goals</div>
          </div>
        </div>

        <div class="col-sm-6 col-xl-3">
          <div class="sb-stat-card h-100">
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small fw-semibold text-secondary">Pending Requests</span>
              <span class="sb-stat-icon" style="background:#fef3c7;color:#d97706;"><i class="bi bi-hourglass-split"></i></span>
            </div>
            <div class="fs-2 fw-bold"><c:out value="${pendingCount}"/></div>
            <div class="small text-muted"><c:out value="${pendingReceivedCount}"/> awaiting your reply</div>
          </div>
        </div>

        <div class="col-sm-6 col-xl-3">
          <div class="sb-stat-card h-100">
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small fw-semibold text-secondary">Accepted Exchanges</span>
              <span class="sb-stat-icon" style="background:#dcfce7;color:#15803d;"><i class="bi bi-check-circle-fill"></i></span>
            </div>
            <div class="fs-2 fw-bold"><c:out value="${acceptedCount}"/></div>
            <div class="small text-muted">Confirmed matches</div>
          </div>
        </div>
      </div>

      <!-- Quick Actions & Chart Row -->
      <div class="row g-4 mb-4">
        <div class="col-md-5">
          <div class="sb-card p-4 h-100">
            <h6 class="fw-bold mb-3"><i class="bi bi-bar-chart-fill text-primary me-2"></i>Your Skill &amp; Request Overview</h6>
            <canvas id="dashboardChart" height="220"></canvas>
          </div>
        </div>

        <div class="col-md-7">
          <div class="sb-card p-4 h-100 d-flex flex-column">
            <div class="d-flex justify-content-between align-items-center mb-3">
              <h6 class="fw-bold mb-0"><i class="bi bi-clock-history text-primary me-2"></i>Recent Exchange Activity</h6>
              <a href="${pageContext.request.contextPath}/my-requests" class="small fw-bold text-decoration-none">View All</a>
            </div>

            <c:choose>
              <c:when test="${empty recentActivity}">
                <div class="text-center text-secondary py-4 my-auto">
                  <i class="bi bi-inbox fs-2 d-block mb-2"></i>
                  No exchange requests yet. Browse skills to send your first request!
                </div>
              </c:when>
              <c:otherwise>
                <div class="table-responsive">
                  <table class="table table-hover align-middle small mb-0">
                    <thead class="table-light">
                      <tr>
                        <th>Skill</th>
                        <th>Peer</th>
                        <th>Direction</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="er" items="${recentActivity}">
                        <tr>
                          <td class="fw-semibold"><c:out value="${er.skillName}"/></td>
                          <td>
                            <c:choose>
                              <c:when test="${er.requesterId == sessionScope.student.studentId}">
                                <a href="${pageContext.request.contextPath}/student-details?id=${er.receiverId}" class="text-decoration-none">
                                  <c:out value="${er.receiverName}"/>
                                </a>
                              </c:when>
                              <c:otherwise>
                                <a href="${pageContext.request.contextPath}/student-details?id=${er.requesterId}" class="text-decoration-none">
                                  <c:out value="${er.requesterName}"/>
                                </a>
                              </c:otherwise>
                            </c:choose>
                          </td>
                          <td>
                            <c:choose>
                              <c:when test="${er.requesterId == sessionScope.student.studentId}">
                                <span class="badge bg-primary-subtle text-primary">Sent</span>
                              </c:when>
                              <c:otherwise>
                                <span class="badge bg-info-subtle text-info-emphasis">Received</span>
                              </c:otherwise>
                            </c:choose>
                          </td>
                          <td>
                            <span class="badge ${er.status == 'ACCEPTED' ? 'bg-success' : (er.status == 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark')}">
                              <c:out value="${er.status}"/>
                            </span>
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </div>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>

      <!-- My Listed Skills Quick View -->
      <div class="sb-card p-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
          <h6 class="fw-bold mb-0"><i class="bi bi-journal-code text-primary me-2"></i>Your Listed Skills</h6>
          <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/skills?mine=1" class="btn btn-sm sb-btn-outline">Manage Skills</a>
            <a href="${pageContext.request.contextPath}/add-skill" class="btn btn-sm sb-btn-primary">Add New</a>
          </div>
        </div>

        <c:choose>
          <c:when test="${empty mySkills}">
            <p class="text-secondary small mb-0">You haven&apos;t added any skills yet. Add a TEACH or LEARN skill to get started.</p>
          </c:when>
          <c:otherwise>
            <div class="row g-3">
              <c:forEach var="sk" items="${mySkills}">
                <div class="col-md-6">
                  <div class="border rounded-3 p-3 h-100">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                      <span class="${sk.skillType == 'TEACH' ? 'sb-badge-teach' : 'sb-badge-learn'}"><c:out value="${sk.skillType}"/></span>
                      <a href="${pageContext.request.contextPath}/update-skill?id=${sk.skillId}" class="small text-decoration-none fw-semibold">
                        <i class="bi bi-pencil-square"></i> Edit
                      </a>
                    </div>
                    <div class="fw-bold"><c:out value="${sk.skillName}"/></div>
                    <p class="small text-secondary mb-0 mt-1"><c:out value="${sk.description}"/></p>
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
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
  (function () {
    var ctx = document.getElementById("dashboardChart");
    if (!ctx) return;
    new Chart(ctx, {
      type: "doughnut",
      data: {
        labels: ["Skills Offered", "Skills Wanted", "Pending Requests", "Accepted Requests"],
        datasets: [{
          data: [${teachCount}, ${learnCount}, ${pendingCount}, ${acceptedCount}],
          backgroundColor: ["#2563eb", "#7c3aed", "#f59e0b", "#16a34a"],
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { position: "bottom" }
        },
        cutout: "62%"
      }
    });
  })();
</script>
</body>
</html>
