<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("skills") == null) {
        response.sendRedirect(request.getContextPath() + "/skills");
        return;
    }
    request.setAttribute("activeNav", "skills");
    request.setAttribute("activeSide", Boolean.TRUE.equals(request.getAttribute("mineOnly")) ? "myskills" : "browse");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>${mineOnly ? 'My Skills' : 'Explore Skills'} &mdash; SkillBridge</title>
  <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jspf" %>

<div class="container py-4">
  <div class="row g-4">
    <c:if test="${not empty sessionScope.student}">
      <div class="col-lg-3">
        <%@ include file="/WEB-INF/includes/sidebar.jspf" %>
      </div>
    </c:if>

    <div class="${not empty sessionScope.student ? 'col-lg-9' : 'col-12'}">
      <%@ include file="/WEB-INF/includes/alerts.jspf" %>

      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h2 class="fw-bold mb-1">
            <c:choose>
              <c:when test="${mineOnly}">My Listed Skills</c:when>
              <c:otherwise>Browse Campus Skills</c:otherwise>
            </c:choose>
          </h2>
          <p class="text-secondary mb-0">
            Search skills by topic, filter by TEACH / LEARN, and connect with peer students.
          </p>
        </div>
        <c:if test="${not empty sessionScope.student}">
          <a href="${pageContext.request.contextPath}/add-skill" class="btn sb-btn-primary px-3">
            <i class="bi bi-plus-circle me-1"></i>Add Skill
          </a>
        </c:if>
      </div>

      <!-- Search & Filter Bar -->
      <div class="sb-card p-3 mb-4">
        <form action="${pageContext.request.contextPath}/skills" method="get" class="row g-2 align-items-center">
          <c:if test="${mineOnly}">
            <input type="hidden" name="mine" value="1">
          </c:if>
          <div class="col-md-5">
            <div class="input-group">
              <span class="input-group-text bg-white border-end-0"><i class="bi bi-search text-muted"></i></span>
              <input type="text" class="form-control border-start-0" name="q"
                     value="<c:out value='${searchQuery}'/>" placeholder="Search Java, SQL, UI/UX, student name...">
            </div>
          </div>
          <div class="col-md-3">
            <select name="type" class="form-select">
              <option value="ALL" ${selectedType == 'ALL' ? 'selected' : ''}>All Skill Types</option>
              <option value="TEACH" ${selectedType == 'TEACH' ? 'selected' : ''}>TEACH (Offered)</option>
              <option value="LEARN" ${selectedType == 'LEARN' ? 'selected' : ''}>LEARN (Wanted)</option>
            </select>
          </div>
          <div class="col-md-4 d-flex gap-2">
            <button type="submit" class="btn sb-btn-primary flex-grow-1">Apply Filter</button>
            <a href="${pageContext.request.contextPath}/skills${mineOnly ? '?mine=1' : ''}" class="btn sb-btn-outline">Reset</a>
          </div>
        </form>

        <c:if test="${not empty sessionScope.student}">
          <div class="d-flex gap-2 mt-3 pt-2 border-top small">
            <a href="${pageContext.request.contextPath}/skills"
               class="btn btn-sm ${!mineOnly ? 'btn-primary' : 'btn-outline-secondary'} rounded-pill px-3">
              All Student Skills
            </a>
            <a href="${pageContext.request.contextPath}/skills?mine=1"
               class="btn btn-sm ${mineOnly ? 'btn-primary' : 'btn-outline-secondary'} rounded-pill px-3">
              My Skills Only
            </a>
          </div>
        </c:if>
      </div>

      <!-- Skills Grid -->
      <c:choose>
        <c:when test="${empty skills}">
          <div class="sb-card p-5 text-center text-secondary">
            <i class="bi bi-search fs-1 d-block mb-2 text-primary"></i>
            <h5 class="fw-bold text-dark">No matching skills found</h5>
            <p class="mb-3">Try clearing your search filter or add a new skill to the platform.</p>
            <a href="${pageContext.request.contextPath}/skills" class="btn sb-btn-outline">Show All Skills</a>
          </div>
        </c:when>
        <c:otherwise>
          <div class="row g-4">
            <c:forEach var="sk" items="${skills}">
              <div class="col-md-6">
                <div class="sb-card sb-card-hover p-4 h-100 d-flex flex-column">
                  <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="${sk.skillType == 'TEACH' ? 'sb-badge-teach' : 'sb-badge-learn'}">
                      <c:out value="${sk.skillType}"/>
                    </span>
                    <span class="small text-muted">
                      <c:out value="${sk.studentCourse}"/> &bull; Sem <c:out value="${sk.studentSemester}"/>
                    </span>
                  </div>

                  <h5 class="fw-bold mb-2"><c:out value="${sk.skillName}"/></h5>
                  <p class="small text-secondary flex-grow-1 mb-3"><c:out value="${sk.description}"/></p>

                  <div class="d-flex flex-wrap justify-content-between align-items-center pt-3 border-top gap-2">
                    <div class="d-flex align-items-center gap-2">
                      <span class="sb-avatar" style="width:32px;height:32px;font-size:0.75rem;">
                        <c:out value="${sk.studentInitials}"/>
                      </span>
                      <div>
                        <c:choose>
                          <c:when test="${not empty sessionScope.student}">
                            <a href="${pageContext.request.contextPath}/student-details?id=${sk.studentId}"
                               class="small fw-bold text-dark text-decoration-none">
                              <c:out value="${sk.studentName}"/>
                            </a>
                          </c:when>
                          <c:otherwise>
                            <span class="small fw-bold text-dark"><c:out value="${sk.studentName}"/></span>
                          </c:otherwise>
                        </c:choose>
                      </div>
                    </div>

                    <div class="d-flex gap-2">
                      <c:choose>
                        <c:when test="${empty sessionScope.student}">
                          <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-sm sb-btn-primary">
                            Login to Request
                          </a>
                        </c:when>
                        <c:when test="${sk.studentId == sessionScope.student.studentId}">
                          <a href="${pageContext.request.contextPath}/update-skill?id=${sk.skillId}" class="btn btn-sm btn-outline-primary">
                            <i class="bi bi-pencil"></i> Edit
                          </a>
                          <form action="${pageContext.request.contextPath}/DeleteSkillServlet" method="post" class="d-inline"
                                onsubmit="return confirm('Delete this skill? Any linked requests will also be removed.');">
                            <input type="hidden" name="skillId" value="${sk.skillId}">
                            <button type="submit" class="btn btn-sm btn-outline-danger">
                              <i class="bi bi-trash"></i>
                            </button>
                          </form>
                        </c:when>
                        <c:when test="${requestedSkillIds.contains(sk.skillId)}">
                          <a href="${pageContext.request.contextPath}/my-requests?tab=sent" class="btn btn-sm btn-outline-success bg-success-subtle text-success fw-semibold">
                            <i class="bi bi-check2-circle me-1"></i>Requested
                          </a>
                        </c:when>
                        <c:otherwise>
                          <button type="button" class="btn btn-sm sb-btn-primary"
                                  data-bs-toggle="modal" data-bs-target="#sendRequestModal"
                                  data-skill-id="${sk.skillId}"
                                  data-skill-name="<c:out value='${sk.skillName}'/>"
                                  data-peer-name="<c:out value='${sk.studentName}'/>"
                                  data-skill-type="<c:out value='${sk.skillType}'/>">
                            <i class="bi bi-send me-1"></i>Send Request
                          </button>
                        </c:otherwise>
                      </c:choose>
                    </div>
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

<!-- Send Exchange Request Modal -->
<c:if test="${not empty sessionScope.student}">
<div class="modal fade" id="sendRequestModal" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content border-0 shadow-lg rounded-4">
      <form action="${pageContext.request.contextPath}/SendRequestServlet" method="post" class="needs-validation" novalidate>
        <div class="modal-header border-0 pb-0">
          <div>
            <h5 class="modal-title fw-bold" id="modalSkillTitle">Send Exchange Request</h5>
            <div class="small text-secondary" id="modalPeerSubtitle"></div>
          </div>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <input type="hidden" name="skillId" id="modalSkillId">
          <div class="mb-3">
            <label for="modalRequestMessage" class="form-label fw-semibold">Message to Peer</label>
            <textarea class="form-control" id="modalRequestMessage" name="message" rows="4"
                      minlength="5" maxlength="1000" required
                      placeholder="Introduce yourself and propose a schedule or skill swap..."></textarea>
            <div class="invalid-feedback">Please write a message (at least 5 characters).</div>
          </div>
        </div>
        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn sb-btn-primary px-4">
            <i class="bi bi-send me-1"></i>Send Request
          </button>
        </div>
      </form>
    </div>
  </div>
</div>
</c:if>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
