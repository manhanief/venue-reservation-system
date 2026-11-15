<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.5b Pending requests: list + detail + approve/reject (Flow 3a, steps 3a.1–3a.12).
     Attributes: pending, sel, checks, clash, canApprove, timeline, q, rejectError, rejectRemarks, navPending. --%>
<c:set var="pageTitle" value="Requests" />
<c:set var="activeNav" value="requests" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_admin.jspf" %>

<header class="vrs-pagehead py-3">
  <div class="container">
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="${ctx}/admin/dashboard"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Admin</a></li>
        <li class="breadcrumb-item active" aria-current="page">Requests</li>
      </ol>
    </nav>
    <h1>Pending requests</h1>
    <p class="lead-sm">Oldest first. Select a request to see the automatic conflict check, then approve or reject it.</p>
  </div>
</header>

<main class="py-4">
  <div class="container">
    <div class="row g-4">

      <div class="col-lg-5">
        <section class="vrs-card" aria-labelledby="listTitle">
          <div class="vrs-card-head d-flex justify-content-between align-items-center gap-2">
            <h2 id="listTitle" class="section-title">Pending <span class="badge rounded-pill status-pending ms-1"><c:out value="${fn:length(pending)}" /></span></h2>
            <form action="${ctx}/admin/requests" method="get" role="search" class="m-0" style="max-width: 230px;">
              <div class="input-group input-group-sm">
                <span class="input-group-text bg-white"><i class="bi bi-search" aria-hidden="true"></i></span>
                <input type="search" class="form-control" name="q" maxlength="60" placeholder="Search" aria-label="Search pending requests" value="<c:out value='${q}' />">
              </div>
            </form>
          </div>
          <div class="list-group list-group-flush req-list" aria-label="Pending requests">
            <c:forEach items="${pending}" var="r">
              <c:url var="itemUrl" value="/admin/requests"><c:param name="id" value="${r.id}" /><c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if></c:url>
              <a href="<c:out value='${itemUrl}' />" class="list-group-item list-group-item-action${r.id == sel.id ? ' active' : ''}" ${r.id == sel.id ? 'aria-current="true"' : ''}>
                <div class="d-flex justify-content-between gap-2">
                  <span class="req-title">#<c:out value="${r.id}" /> <c:out value="${r.activityName}" /></span>
                  <c:choose>
                    <c:when test="${r.conflict}"><span class="flag flag-conflict"><i class="bi bi-exclamation-triangle" aria-hidden="true"></i>Conflict</span></c:when>
                    <c:otherwise><span class="flag flag-ok"><i class="bi bi-check-circle" aria-hidden="true"></i>Clear</span></c:otherwise>
                  </c:choose>
                </div>
                <div class="req-meta mt-1"><i class="bi bi-person me-1" aria-hidden="true"></i><c:out value="${r.applicantName}" /></div>
                <div class="req-meta"><span class="venue-code me-1"><c:out value="${r.venueCode}" /></span><c:out value="${r.dayLabel}" /> &middot; <c:out value="${r.timeRange}" /> &middot; <c:out value="${r.expectedAttendees}" /> pax</div>
              </a>
            </c:forEach>
          </div>
          <c:if test="${empty pending}">
            <div class="text-center text-muted-2 small p-4"><i class="bi bi-inbox fs-3 d-block mb-1" aria-hidden="true"></i>
              <c:choose><c:when test="${not empty q}">No pending request matches "<c:out value='${q}' />".</c:when><c:otherwise>No pending requests. Nice work!</c:otherwise></c:choose>
            </div>
          </c:if>
        </section>
      </div>

      <div class="col-lg-7">
        <c:if test="${not empty sel}">
          <section class="vrs-card sticky-lg" aria-labelledby="detTitle">
            <div class="vrs-card-head d-flex flex-wrap justify-content-between align-items-center gap-2">
              <h2 id="detTitle" class="section-title">#<c:out value="${sel.id}" /> <c:out value="${sel.activityName}" /></h2>
              <span class="status-badge status-pending"><i class="bi bi-hourglass-split" aria-hidden="true"></i>Pending</span>
            </div>
            <div class="p-3 p-md-4">
              <dl class="summary-list mb-3">
                <div><dt><i class="bi bi-person" aria-hidden="true"></i>Applicant</dt><dd><c:out value="${sel.applicantName}" /><div class="small text-muted-2 fw-normal"><c:out value="${sel.applicantEmail}" /></div></dd></div>
                <div><dt><i class="bi bi-building" aria-hidden="true"></i>Venue</dt><dd><c:out value="${sel.venueName}" /> <span class="venue-code ms-1"><c:out value="${sel.venueCode}" /></span><div class="small text-muted-2 fw-normal"><c:out value="${sel.venueLocation}" /></div></dd></div>
                <div><dt><i class="bi bi-calendar3" aria-hidden="true"></i>Date &amp; time</dt><dd><c:out value="${sel.dayLabel}" /><div class="small text-muted-2 fw-normal"><c:out value="${sel.timeRange}" /> (<c:out value="${sel.hours}" /> hours)</div></dd></div>
                <div><dt><i class="bi bi-people" aria-hidden="true"></i>Attendees vs capacity</dt>
                  <dd class="flex-grow-1"><c:out value="${sel.expectedAttendees}" /> <span class="text-muted-2 fw-normal">/ <c:out value="${sel.venueCapacity}" /> capacity (<c:out value="${sel.capacityPct}" />%)</span>
                    <div class="cap-bar mt-1" style="max-width:260px"><span style="width:${sel.capacityPct}%"></span></div></dd></div>
                <div><dt><i class="bi bi-chat-left-text" aria-hidden="true"></i>Purpose</dt><dd class="fw-normal"><c:out value="${sel.purpose}" /></dd></div>
                <div><dt><i class="bi bi-clock-history" aria-hidden="true"></i>Submitted</dt><dd class="fw-normal"><c:out value="${sel.submittedLabel}" /></dd></div>
              </dl>

              <div class="result-box mb-3 ${empty clash ? 'available' : 'conflict'}">
                <div class="result-title mb-1">
                  <c:choose>
                    <c:when test="${empty clash}"><i class="bi bi-shield-check" aria-hidden="true"></i>NO CONFLICT</c:when>
                    <c:otherwise><i class="bi bi-exclamation-octagon-fill" aria-hidden="true"></i>CONFLICT FOUND</c:otherwise>
                  </c:choose>
                </div>
                <p class="small mb-2">
                  <c:choose>
                    <c:when test="${empty clash}"><c:out value="${sel.venueCode}" /> has no approved booking or blocked period between <c:out value="${sel.timeRange}" /> on <c:out value="${sel.dayLabel}" />.</c:when>
                    <c:when test="${clash.blocked}">Overlaps blocked period <strong>"<c:out value="${clash.label}" />"</strong>, <c:out value="${clash.timeRange}" />, at <c:out value="${sel.venueCode}" />.</c:when>
                    <c:otherwise>Overlaps approved reservation <strong><c:out value="${clash.label}" /></strong>, <c:out value="${clash.timeRange}" />, at <c:out value="${sel.venueCode}" />. Approving would double-book the venue.</c:otherwise>
                  </c:choose>
                </p>
                <ul class="check-list">
                  <c:forEach items="${checks}" var="ck">
                    <li><i class="bi ${ck.ok ? 'bi-check-circle-fill' : 'bi-x-circle-fill'}" aria-hidden="true"></i><span><c:out value="${ck.text}" /></span></li>
                  </c:forEach>
                </ul>
                <div class="timeline mt-2" aria-hidden="true">
                  <div class="tl-track">
                    <c:forEach items="${timeline}" var="t"><div class="tl-block ${t.css}" style="${t.style}"><c:out value="${t.label}" /></div></c:forEach>
                  </div>
                  <div class="tl-ticks">
                    <span style="left:0%;transform:none">08:00</span><span style="left:28.571%">12:00</span>
                    <span style="left:57.143%">16:00</span><span style="left:85.714%" class="tl-minor">20:00</span><span style="left:100%;transform:translateX(-100%)">22:00</span>
                  </div>
                </div>
              </div>

              <div class="d-flex flex-wrap justify-content-end gap-2">
                <button type="button" class="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#rejectModal"><i class="bi bi-x-circle me-1" aria-hidden="true"></i>Reject</button>
                <button type="button" class="btn btn-success" data-bs-toggle="modal" data-bs-target="#approveModal" ${canApprove ? '' : 'disabled'}><i class="bi bi-check2-circle me-1" aria-hidden="true"></i>Approve</button>
              </div>
              <c:if test="${not canApprove}">
                <p class="small text-danger text-end mt-2 mb-0"><i class="bi bi-lock me-1" aria-hidden="true"></i>Approve is disabled because a check above failed. Reject it with remarks, or ask the applicant to change the request.</p>
              </c:if>
            </div>
          </section>

          <%-- Approve confirm modal --%>
          <div class="modal fade" id="approveModal" tabindex="-1" aria-labelledby="apTitle" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
              <div class="modal-content">
                <form action="${ctx}/admin/requests" method="post" class="needs-validation" novalidate>
                  <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
                  <input type="hidden" name="action" value="approve">
                  <input type="hidden" name="reservationId" value="${sel.id}">
                  <div class="modal-header">
                    <h2 class="modal-title fs-5" id="apTitle"><i class="bi bi-check2-circle text-success me-2" aria-hidden="true"></i>Approve request #<c:out value="${sel.id}" />?</h2>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                  </div>
                  <div class="modal-body">
                    <div class="p-3 rounded-3 bg-light border small mb-3">
                      <div class="fw-semibold"><c:out value="${sel.activityName}" /></div>
                      <div class="text-muted-2"><c:out value="${sel.venueCode}" /> &middot; <c:out value="${sel.dayLabel}" /> &middot; <c:out value="${sel.timeRange}" /> &middot; <c:out value="${sel.expectedAttendees}" /> pax</div>
                    </div>
                    <div class="alert alert-success small d-flex gap-2 mb-3"><i class="bi bi-shield-check" aria-hidden="true"></i>
                      <div>Automatic check: <strong>no overlap</strong> with approved bookings or blocked periods. The system checks again while saving.</div></div>
                    <div class="d-flex justify-content-between align-items-end">
                      <label for="apRemarks" class="form-label">Remarks to applicant <span class="text-muted-2 fw-normal">(optional)</span></label>
                      <span class="small text-muted-2" data-counter-for="apRemarks"></span>
                    </div>
                    <textarea class="form-control" id="apRemarks" name="remarks" rows="2" maxlength="255" placeholder="e.g. Please return the keys after the event."></textarea>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-success"><i class="bi bi-check2 me-1" aria-hidden="true"></i>Yes, approve</button>
                  </div>
                </form>
              </div>
            </div>
          </div>

          <%-- Reject modal: remarks REQUIRED --%>
          <div class="modal fade" id="rejectModal" tabindex="-1" aria-labelledby="rjTitle" aria-hidden="true" ${not empty rejectError ? 'data-open-on-load' : ''}>
            <div class="modal-dialog modal-dialog-centered">
              <div class="modal-content">
                <form action="${ctx}/admin/requests" method="post" class="needs-validation" novalidate>
                  <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
                  <input type="hidden" name="action" value="reject">
                  <input type="hidden" name="reservationId" value="${sel.id}">
                  <div class="modal-header">
                    <h2 class="modal-title fs-5" id="rjTitle"><i class="bi bi-x-octagon text-danger me-2" aria-hidden="true"></i>Reject request #<c:out value="${sel.id}" />?</h2>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                  </div>
                  <div class="modal-body">
                    <div class="p-3 rounded-3 bg-light border small mb-3">
                      <div class="fw-semibold"><c:out value="${sel.activityName}" /></div>
                      <div class="text-muted-2"><c:out value="${sel.venueCode}" /> &middot; <c:out value="${sel.dayLabel}" /> &middot; <c:out value="${sel.timeRange}" /> &middot; <c:out value="${sel.expectedAttendees}" /> pax</div>
                    </div>
                    <div class="d-flex justify-content-between align-items-end">
                      <label for="rjRemarks" class="form-label">Remarks to applicant<span class="req" aria-hidden="true">*</span></label>
                      <span class="small text-muted-2" data-counter-for="rjRemarks"></span>
                    </div>
                    <textarea class="form-control${not empty rejectError ? ' is-invalid' : ''}" id="rjRemarks" name="remarks" rows="3" required minlength="5" maxlength="255"
                              placeholder="Explain why, and suggest an alternative if possible."><c:out value="${rejectRemarks}" /></textarea>
                    <div class="invalid-feedback"><c:out value="${empty rejectError ? 'Remarks are required when rejecting a request (at least 5 characters).' : rejectError}" /></div>
                    <div class="form-text">The applicant sees these remarks in My Reservations.</div>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-danger"><i class="bi bi-x-circle me-1" aria-hidden="true"></i>Reject request</button>
                  </div>
                </form>
              </div>
            </div>
          </div>
        </c:if>
      </div>
    </div>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
