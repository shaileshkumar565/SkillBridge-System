<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("targetStudent") == null) {
        response.sendRedirect(request.getContextPath() + "/skills");
        return;
    }
    request.setAttribute("activeNav", "skills");
    request.setAttribute("activeSide", "browse");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title><c:out value="${targetStudent.fullName}"/> &mdash; Student Profile</title>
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
      <div class="mb-3">
        <a href="${pageContext.request.contextPath}/skills" class="btn btn-sm sb-btn-outline">
          <i class="bi bi-arrow-left me-1"></i>Back to Skills
        </a>
      </div>

      <div class="sb-card p-4 mb-4">
        <div class="d-flex flex-wrap align-items-center gap-3">
          <div class="sb-avatar sb-avatar-lg"><c:out value="${targetStudent.initials}"/></div>
          <div>
            <h3 class="fw-bold mb-1"><c:out value="${targetStudent.fullName}"/></h3>
            <div class="text-secondary">
              <i class="bi bi-mortarboard me-1"></i><c:out value="${targetStudent.course}"/> &bull;
              Semester <c:out value="${targetStudent.semester}"/>
            </div>
            <div class="small text-muted mt-1">
              <i class="bi bi-envelope me-1"></i><c:out value="${targetStudent.email}"/>
            </div>
          </div>
        </div>
      </div>

      <h5 class="fw-bold mb-3">Skills Listed by <c:out value="${targetStudent.fullName}"/></h5>

      <c:choose>
        <c:when test="${empty studentSkills}">
          <div class="sb-card p-4 text-secondary">This student hasn&apos;t listed any skills yet.</div>
        </c:when>
        <c:otherwise>
          <div class="row g-3">
            <c:forEach var="sk" items="${studentSkills}">
              <div class="col-md-6">
                <div class="sb-card p-4 h-100 d-flex flex-column">
                  <div class="mb-2">
                    <span class="${sk.skillType == 'TEACH' ? 'sb-badge-teach' : 'sb-badge-learn'}">
                      <c:out value="${sk.skillType}"/>
                    </span>
                  </div>
                  <h5 class="fw-bold"><c:out value="${sk.skillName}"/></h5>
                  <p class="small text-secondary flex-grow-1"><c:out value="${sk.description}"/></p>

                  <c:if test="${sk.studentId != sessionScope.student.studentId}">
                    <c:choose>
                      <c:when test="${requestedSkillIds.contains(sk.skillId)}">
                        <a href="${pageContext.request.contextPath}/my-requests?tab=sent" class="btn btn-sm btn-outline-success">
                          <i class="bi bi-check2-circle me-1"></i>Request Already Sent
                        </a>
                      </c:when>
                      <c:otherwise>
                        <button type="button" class="btn btn-sm sb-btn-primary"
                                data-bs-toggle="modal" data-bs-target="#sendRequestModal"
                                data-skill-id="${sk.skillId}"
                                data-skill-name="<c:out value='${sk.skillName}'/>"
                                data-peer-name="<c:out value='${targetStudent.fullName}'/>"
                                data-skill-type="<c:out value='${sk.skillType}'/>">
                          <i class="bi bi-send me-1"></i>Send Exchange Request
                        </button>
                      </c:otherwise>
                    </c:choose>
                  </c:if>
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
          <input type="hidden" name="targetStudentId" value="${targetStudent.studentId}">
          <div class="mb-3">
            <label for="modalRequestMessage" class="form-label fw-semibold">Message to Peer</label>
            <textarea class="form-control" id="modalRequestMessage" name="message" rows="4"
                      minlength="5" maxlength="1000" required></textarea>
          </div>
        </div>
        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn sb-btn-primary px-4">Send Request</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
