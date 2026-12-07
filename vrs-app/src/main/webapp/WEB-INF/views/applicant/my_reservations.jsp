<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.4 My Reservations (Flow 2, steps 2.26–2.37).
     Attributes: rows, counts, total, page, pages, from, to, status, q, sort, dir, highlight. --%>
<c:set var="pageTitle" value="My Reservations" />
<c:set var="activeNav" value="myReservations" />
<c:set var="listPath" value="/my-reservations" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_applicant.jspf" %>

<header class="vrs-pagehead py-3">
  <div class="container d-flex flex-wrap align-items-end justify-content-between gap-3">
    <div>
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
          <li class="breadcrumb-item"><a href="${ctx}/venues"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Home</a></li>
          <li class="breadcrumb-item active" aria-current="page">My Reservations</li>
        </ol>
      </nav>
      <h1>My Reservations</h1>
    </div>
    <a href="${ctx}/venues" class="btn btn-primary btn-sm"><i class="bi bi-plus-lg me-1" aria-hidden="true"></i>New reservation</a>
  </div>
</header>

<main class="py-4">
  <div class="container">

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
      <ul class="nav status-pills gap-2" aria-label="Filter by status">
        <c:forEach items="${counts}" var="cnt"><c:set var="s" value="${cnt.key}" />
          <c:url var="pillUrl" value="/my-reservations">
            <c:if test="${s != 'All'}"><c:param name="status" value="${s}" /></c:if>
            <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
          </c:url>
          <c:set var="pillActive" value="${(s == 'All' and empty status) or s == status}" />
          <%-- Rejected (and Pending) exist only in old history: show their filter only when there are such rows --%>
          <c:if test="${(s != 'Rejected' and s != 'Pending') or cnt.value > 0 or pillActive}">
          <li class="nav-item">
            <a class="nav-link${pillActive ? ' active' : ''}" ${pillActive ? 'aria-current="page"' : ''} href="<c:out value='${pillUrl}' />">
              <c:if test="${s != 'All'}"><span class="status-dot" style="background:var(--vrs-${fn:toLowerCase(s)}-dot)"></span></c:if>
              <c:out value="${s}" /> <span class="count"><c:out value="${counts[s]}" /></span>
            </a>
          </li>
          </c:if>
        </c:forEach>
      </ul>
      <form class="d-flex" action="${ctx}/my-reservations" method="get" role="search" style="max-width: 340px; width: 100%;">
        <c:if test="${not empty status}"><input type="hidden" name="status" value="<c:out value='${status}' />"></c:if>
        <div class="input-group">
          <span class="input-group-text bg-white"><i class="bi bi-search" aria-hidden="true"></i></span>
          <input type="search" class="form-control" name="q" maxlength="60" placeholder="Search activity or venue"
                 aria-label="Search activity or venue" value="<c:out value='${q}' />">
          <button class="btn btn-outline-primary" type="submit">Search</button>
        </div>
      </form>
    </div>

    <section class="vrs-card" aria-label="My reservations">
      <c:choose>
        <c:when test="${counts['All'] == 0}">
          <div class="empty-state">
            <div class="empty-icon"><i class="bi bi-calendar-plus" aria-hidden="true"></i></div>
            <h2 class="h5 fw-bold">You have no reservations yet</h2>
            <p class="text-muted-2 mb-3">Find a venue, check availability and make your first booking.</p>
            <a class="btn btn-primary" href="${ctx}/venues"><i class="bi bi-search me-1" aria-hidden="true"></i>Find a venue</a>
          </div>
        </c:when>
        <c:otherwise>
          <div class="table-responsive">
            <table class="table vrs-table table-stack table-hover align-middle">
              <thead>
                <tr>
                  <c:set var="col" value="id" /><c:set var="colLabel" value="ID" /><c:set var="colCss" value="" />
                  <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="activity" /><c:set var="colLabel" value="Activity" />
                  <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <th scope="col">Venue</th>
                  <c:set var="col" value="date" /><c:set var="colLabel" value="Date & time" />
                  <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="pax" /><c:set var="colLabel" value="Attendees" /><c:set var="colCss" value="text-end" />
                  <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="status" /><c:set var="colLabel" value="Status" /><c:set var="colCss" value="" />
                  <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <th scope="col">Notes</th>
                  <th scope="col" class="text-end">Action</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach items="${rows}" var="r">
                  <tr class="${r.id == highlight ? 'row-new' : ''}">
                    <td data-label="ID" class="fw-semibold">#<c:out value="${r.id}" />
                      <c:if test="${r.id == highlight}"><span class="badge text-bg-primary ms-1">New</span></c:if></td>
                    <td data-label="Activity" class="fw-semibold"><c:out value="${r.activityName}" /></td>
                    <td data-label="Venue"><span class="venue-code"><c:out value="${r.venueCode}" /></span><div class="small text-muted-2"><c:out value="${r.venueName}" /></div></td>
                    <td data-label="Date & time" class="when"><c:out value="${r.dayLabel}" /><div class="small text-muted-2"><c:out value="${r.timeRange}" /></div></td>
                    <td data-label="Attendees" class="text-end"><c:out value="${r.expectedAttendees}" /></td>
                    <td data-label="Status"><span class="status-badge status-${r.statusCss}"><i class="bi ${r.statusIcon}" aria-hidden="true"></i><c:out value="${r.status}" /></span></td>
                    <td data-label="Notes" class="remarks">
                      <c:choose>
                        <c:when test="${r.status == 'Cancelled' and r.cancelledByAdmin}"><span class="fw-semibold text-danger"><i class="bi bi-person-gear me-1" aria-hidden="true"></i>Cancelled by administrator:</span> <c:out value="${r.cancelReason}" /></c:when>
                        <c:when test="${r.status == 'Cancelled'}"><span class="fw-semibold text-body">Your reason:</span> <c:out value="${r.cancelReason}" /></c:when>
                        <c:when test="${not empty r.adminRemarks}"><i class="bi bi-chat-left-quote me-1" aria-hidden="true"></i><c:out value="${r.adminRemarks}" /></c:when>
                        <c:when test="${r.bookedByAdmin}"><i class="bi bi-person-gear me-1" aria-hidden="true"></i>Booked for you by an administrator.</c:when>
                        <c:when test="${r.status == 'Pending'}">Waiting for administrator review.</c:when>
                        <c:otherwise>&mdash;</c:otherwise>
                      </c:choose>
                    </td>
                    <td data-label="Action" class="text-end">
                      <c:choose>
                        <c:when test="${r.cancellable}">
                          <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal" data-bs-target="#cancelModal"
                                  data-id="${r.id}" data-activity="<c:out value='${r.activityName}' />"
                                  data-when="<c:out value='${r.venueCode} · ${r.dayLabel} · ${r.timeRange}' />">
                            <i class="bi bi-x-circle me-1" aria-hidden="true"></i>Cancel</button>
                        </c:when>
                        <c:otherwise>
                          <button type="button" class="btn btn-sm btn-outline-secondary" disabled aria-describedby="why${r.id}"><i class="bi bi-x-circle me-1" aria-hidden="true"></i>Cancel</button>
                          <span id="why${r.id}" class="muted-reason"><c:out value="${r.cancelBlockReason}" /></span>
                        </c:otherwise>
                      </c:choose>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty rows}">
                  <tr><td colspan="8" class="text-center text-muted-2 py-4"><i class="bi bi-search me-1" aria-hidden="true"></i>No reservations match this filter.</td></tr>
                </c:if>
              </tbody>
            </table>
          </div>
          <div class="table-foot">
            <span>
              <c:choose>
                <c:when test="${total == 0}">Showing 0 reservations</c:when>
                <c:otherwise>Showing <c:out value="${from}" />&ndash;<c:out value="${to}" /> of <c:out value="${total}" /> reservation${total == 1 ? '' : 's'}</c:otherwise>
              </c:choose>
            </span>
            <nav aria-label="Reservation pages">
              <ul class="pagination pagination-sm">
                <c:forEach begin="0" end="${pages + 1}" var="i">
                  <c:set var="target" value="${i == 0 ? page - 1 : (i == pages + 1 ? page + 1 : i)}" />
                  <c:set var="disabled" value="${(i == 0 and page == 1) or (i == pages + 1 and page == pages)}" />
                  <c:url var="pageUrl" value="/my-reservations">
                    <c:param name="page" value="${target}" /><c:param name="sort" value="${sort}" /><c:param name="dir" value="${dir}" />
                    <c:if test="${not empty status}"><c:param name="status" value="${status}" /></c:if>
                    <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
                  </c:url>
                  <li class="page-item${disabled ? ' disabled' : ''}${i == page and i > 0 and i <= pages ? ' active' : ''}">
                    <c:choose>
                      <c:when test="${disabled}"><span class="page-link"><i class="bi ${i == 0 ? 'bi-chevron-left' : 'bi-chevron-right'}" aria-hidden="true"></i><span class="visually-hidden">${i == 0 ? 'Previous' : 'Next'}</span></span></c:when>
                      <c:when test="${i == 0 or i == pages + 1}"><a class="page-link" href="<c:out value='${pageUrl}' />"><i class="bi ${i == 0 ? 'bi-chevron-left' : 'bi-chevron-right'}" aria-hidden="true"></i><span class="visually-hidden">${i == 0 ? 'Previous' : 'Next'}</span></a></c:when>
                      <c:otherwise><a class="page-link" href="<c:out value='${pageUrl}' />" ${i == page ? 'aria-current="page"' : ''}><c:out value="${i}" /></a></c:otherwise>
                    </c:choose>
                  </li>
                </c:forEach>
              </ul>
            </nav>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

  </div>
</main>

<!-- Cancel modal: reason REQUIRED (checked in the browser and again on the server) -->
<div class="modal fade" id="cancelModal" tabindex="-1" aria-labelledby="cancelTitle" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <form class="needs-validation" novalidate action="${ctx}/reservations/cancel" method="post">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="reservationId" value="">
        <input type="hidden" name="returnQuery" value="<c:out value='${pageContext.request.queryString}' />">
        <div class="modal-header">
          <h2 class="modal-title fs-5" id="cancelTitle"><i class="bi bi-x-octagon text-danger me-2" aria-hidden="true"></i>Cancel reservation <span class="js-id"></span>?</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <div class="p-3 rounded-3 bg-light border small mb-3">
            <div class="fw-semibold mb-1 js-activity"></div>
            <div class="text-muted-2 js-when"></div>
          </div>
          <div class="d-flex justify-content-between align-items-end">
            <label for="reason" class="form-label">Reason for cancelling<span class="req" aria-hidden="true">*</span></label>
            <span class="small text-muted-2" data-counter-for="reason"></span>
          </div>
          <textarea class="form-control" id="reason" name="cancelReason" rows="3" required minlength="5" maxlength="255"
                    placeholder="e.g. The event has been postponed."></textarea>
          <div class="invalid-feedback">Please give a reason (at least 5 characters).</div>
          <p class="small text-danger mt-3 mb-0"><i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i>This cannot be undone. The time slot will be released for other applicants.</p>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Keep reservation</button>
          <button type="submit" class="btn btn-danger"><i class="bi bi-x-circle me-1" aria-hidden="true"></i>Yes, cancel reservation</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
