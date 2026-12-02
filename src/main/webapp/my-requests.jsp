<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    if (request.getAttribute("receivedRequests") == null) {
        response.sendRedirect(request.getContextPath() + "/my-requests");
        return;
    }
    request.setAttribute("activeNav", "requests");
    request.setAttribute("activeSide", "requests");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Exchange Requests &mdash; SkillBridge</title>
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

      <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
        <div>
          <h2 class="fw-bold mb-1">Skill Exchange Requests</h2>
          <p class="text-secondary mb-0">Respond to incoming peer requests and track requests you have sent.</p>
        </div>
        <a href="${pageContext.request.contextPath}/skills" class="btn sb-btn-primary">
          <i class="bi bi-search me-1"></i>Browse More Skills
        </a>
      </div>

      <!-- Tabs -->
      <ul class="nav nav-pills mb-4 gap-2" role="tablist">
        <li class="nav-item" role="presentation">
          <button class="nav-link ${activeTab == 'received' ? 'active' : ''}" id="received-tab"
                  data-bs-toggle="pill" data-bs-target="#received-pane" type="button" role="tab">
            <i class="bi bi-inbox-fill me-1"></i>Received Requests
            <span class="badge bg-light text-dark ms-1">${receivedRequests.size()}</span>
          </button>
        </li>
        <li class="nav-item" role="presentation">
          <button class="nav-link ${activeTab == 'sent' ? 'active' : ''}" id="sent-tab"
                  data-bs-toggle="pill" data-bs-target="#sent-pane" type="button" role="tab">
            <i class="bi bi-send-fill me-1"></i>Sent Requests
            <span class="badge bg-light text-dark ms-1">${sentRequests.size()}</span>
          </button>
        </li>
      </ul>

      <div class="tab-content">
        <!-- Received Requests -->
        <div class="tab-pane fade ${activeTab == 'received' ? 'show active' : ''}" id="received-pane" role="tabpanel">
          <c:choose>
            <c:when test="${empty receivedRequests}">
              <div class="sb-card p-5 text-center text-secondary">
                <i class="bi bi-inbox fs-1 d-block mb-2"></i>
                No incoming requests yet. Add clear TEACH skills so classmates can find you!
              </div>
            </c:when>
            <c:otherwise>
              <div class="d-flex flex-column gap-3">
                <c:forEach var="er" items="${receivedRequests}">
                  <div class="sb-card p-4">
                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
                      <div>
                        <span class="${er.skillType == 'TEACH' ? 'sb-badge-teach' : 'sb-badge-learn'} me-2"><c:out value="${er.skillType}"/></span>
                        <span class="fw-bold fs-5"><c:out value="${er.skillName}"/></span>
                      </div>
                      <span class="badge rounded-pill px-3 py-2 ${er.status == 'ACCEPTED' ? 'bg-success' : (er.status == 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark')}">
                        <c:out value="${er.status}"/>
                      </span>
                    </div>

                    <div class="small text-secondary mb-2">
                      From:
                      <a href="${pageContext.request.contextPath}/student-details?id=${er.requesterId}" class="fw-bold text-decoration-none">
                        <c:out value="${er.requesterName}"/>
                      </a>
                      (<c:out value="${er.requesterCourse}"/>, Sem <c:out value="${er.requesterSemester}"/>)
                      <c:if test="${er.status == 'ACCEPTED'}">
                        &bull; <span class="text-success fw-semibold"><i class="bi bi-envelope-check me-1"></i><c:out value="${er.requesterEmail}"/></span>
                      </c:if>
                    </div>

                    <div class="p-3 rounded-3 bg-light small mb-3">
                      &ldquo;<c:out value="${er.message}"/>&rdquo;
                    </div>

                    <c:if test="${er.status == 'PENDING'}">
                      <div class="d-flex gap-2">
                        <form action="${pageContext.request.contextPath}/ManageRequestServlet" method="post" class="d-inline">
                          <input type="hidden" name="requestId" value="${er.requestId}">
                          <input type="hidden" name="action" value="ACCEPTED">
                          <button type="submit" class="btn btn-sm btn-success px-3">
                            <i class="bi bi-check-lg me-1"></i>Accept Request
                          </button>
                        </form>
                        <form action="${pageContext.request.contextPath}/ManageRequestServlet" method="post" class="d-inline"
                              onsubmit="return confirm('Reject this exchange request?');">
                          <input type="hidden" name="requestId" value="${er.requestId}">
                          <input type="hidden" name="action" value="REJECTED">
                          <button type="submit" class="btn btn-sm btn-outline-danger px-3">
                            <i class="bi bi-x-lg me-1"></i>Reject
                          </button>
                        </form>
                      </div>
                    </c:if>
                  </div>
                </c:forEach>
              </div>
            </c:otherwise>
          </c:choose>
        </div>

        <!-- Sent Requests -->
        <div class="tab-pane fade ${activeTab == 'sent' ? 'show active' : ''}" id="sent-pane" role="tabpanel">
          <c:choose>
            <c:when test="${empty sentRequests}">
              <div class="sb-card p-5 text-center text-secondary">
                <i class="bi bi-send fs-1 d-block mb-2"></i>
                You haven&apos;t sent any exchange requests yet.
              </div>
            </c:when>
            <c:otherwise>
              <div class="d-flex flex-column gap-3">
                <c:forEach var="er" items="${sentRequests}">
                  <div class="sb-card p-4">
                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
                      <div>
                        <span class="${er.skillType == 'TEACH' ? 'sb-badge-teach' : 'sb-badge-learn'} me-2"><c:out value="${er.skillType}"/></span>
                        <span class="fw-bold fs-5"><c:out value="${er.skillName}"/></span>
                      </div>
                      <span class="badge rounded-pill px-3 py-2 ${er.status == 'ACCEPTED' ? 'bg-success' : (er.status == 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark')}">
                        <c:out value="${er.status}"/>
                      </span>
                    </div>

                    <div class="small text-secondary mb-2">
                      To:
                      <a href="${pageContext.request.contextPath}/student-details?id=${er.receiverId}" class="fw-bold text-decoration-none">
                        <c:out value="${er.receiverName}"/>
                      </a>
                      (<c:out value="${er.receiverCourse}"/>, Sem <c:out value="${er.receiverSemester}"/>)
                      <c:if test="${er.status == 'ACCEPTED'}">
                        &bull; <span class="text-success fw-semibold"><i class="bi bi-envelope-check me-1"></i><c:out value="${er.receiverEmail}"/></span>
                      </c:if>
                    </div>

                    <div class="p-3 rounded-3 bg-light small mb-0">
                      &ldquo;<c:out value="${er.message}"/>&rdquo;
                    </div>
                    <c:if test="${er.status == 'PENDING'}">
                      <div class="mt-3">
                        <form action="${pageContext.request.contextPath}/ManageRequestServlet" method="post" class="d-inline"
                              onsubmit="return confirm('Withdraw this pending exchange request?');">
                          <input type="hidden" name="requestId" value="${er.requestId}">
                          <input type="hidden" name="action" value="WITHDRAW">
                          <button type="submit" class="btn btn-sm btn-outline-secondary">
                            <i class="bi bi-arrow-counterclockwise me-1"></i>Withdraw Request
                          </button>
                        </form>
                      </div>
                    </c:if>
                  </div>
                </c:forEach>
              </div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jspf" %>
</body>
</html>
