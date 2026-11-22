<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.5c Reservation report (Flow 3d, steps 3d.1–3d.7).
     Attributes: venueOptions, rows, total, approved, hours, pages, page, rangeFrom, rangeTo, filterLabel, errors,
     venueId, status, from, to, q, sort, dir, print, keepParams, generated, navPending. --%>
<c:set var="pageTitle" value="Reports" />
<c:set var="activeNav" value="reports" />
<c:set var="listPath" value="/admin/reports" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body ${print ? 'data-autoprint' : ''}>
<%@ include file="/WEB-INF/jspf/navbar_admin.jspf" %>

<c:url var="printUrl" value="/admin/reports">
  <c:forEach items="${keepParams}" var="kp"><c:param name="${kp.key}" value="${kp.value}" /></c:forEach>
  <c:param name="sort" value="${sort}" /><c:param name="dir" value="${dir}" /><c:param name="print" value="1" />
</c:url>
<header class="vrs-pagehead py-3">
  <div class="container d-flex flex-wrap align-items-end justify-content-between gap-3">
    <div>
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
          <li class="breadcrumb-item"><a href="${ctx}/admin/dashboard"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Admin</a></li>
          <li class="breadcrumb-item active" aria-current="page">Reports</li>
        </ol>
      </nav>
      <h1>Reservation report</h1>
      <p class="lead-sm">Filter, sort and print reservations. Booked hours count Approved reservations only.</p>
    </div>
    <c:choose>
      <c:when test="${print}"><button type="button" class="btn btn-primary btn-sm no-print" data-print><i class="bi bi-printer me-1" aria-hidden="true"></i>Print again</button></c:when>
      <c:otherwise><a class="btn btn-primary btn-sm" href="<c:out value='${printUrl}' />"><i class="bi bi-file-earmark-pdf me-1" aria-hidden="true"></i>Download PDF / Print</a></c:otherwise>
    </c:choose>
  </div>
</header>

<main class="py-4">
  <div class="container">
    <div class="print-only mb-3">
      <h1 class="h4 fw-bold mb-1">VRS Reservation Report</h1>
      <div class="small">Generated <c:out value="${generated}" /> by <c:out value="${sessionScope.authUser.fullName}" /> &middot; Filters: <c:out value="${filterLabel}" /></div>
    </div>

    <section class="vrs-card filter-card mb-3 report-filters" aria-label="Report filters">
      <form class="needs-validation row g-3" novalidate action="${ctx}/admin/reports" method="get">
        <div class="col-12 col-md-6 col-xl-3">
          <label for="fVenue" class="form-label">Venue</label>
          <select id="fVenue" name="venueId" class="form-select">
            <option value="">All venues</option>
            <c:forEach items="${venueOptions}" var="v">
              <option value="${v.id}" ${venueId == v.id ? 'selected' : ''}><c:out value="${v.code}" /> &middot; <c:out value="${v.name}" /><c:if test="${not v.active}"> (inactive)</c:if></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-6 col-md-3 col-xl-2">
          <label for="fStatus" class="form-label">Status</label>
          <select id="fStatus" name="status" class="form-select">
            <option value="">All statuses</option>
            <c:forEach items="${['Pending', 'Approved', 'Rejected', 'Cancelled']}" var="s">
              <option ${status == s ? 'selected' : ''}><c:out value="${s}" /></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-6 col-md-3 col-xl-2">
          <label for="fFrom" class="form-label">From</label>
          <input type="date" id="fFrom" name="from" class="form-control${not empty errors.from ? ' is-invalid' : ''}" required value="<c:out value='${from}' />">
          <div class="invalid-feedback"><c:out value="${empty errors.from ? 'Required.' : errors.from}" /></div>
        </div>
        <div class="col-6 col-md-3 col-xl-2">
          <label for="fTo" class="form-label">To</label>
          <input type="date" id="fTo" name="to" class="form-control${not empty errors.to ? ' is-invalid' : ''}" required data-after-or-equal="fFrom" value="<c:out value='${to}' />">
          <div class="invalid-feedback"><c:out value="${empty errors.to ? 'The To date must be on or after the From date.' : errors.to}" /></div>
        </div>
        <div class="col-6 col-md-5 col-xl-3">
          <label for="fKeyword" class="form-label">Keyword</label>
          <input type="search" id="fKeyword" name="q" class="form-control" maxlength="60" placeholder="Activity or applicant" value="<c:out value='${q}' />">
        </div>
        <div class="col-12 d-flex flex-wrap gap-2 justify-content-end">
          <a class="btn btn-light border" href="${ctx}/admin/reports"><i class="bi bi-arrow-counterclockwise me-1" aria-hidden="true"></i>Reset</a>
          <button type="submit" class="btn btn-primary"><i class="bi bi-funnel me-1" aria-hidden="true"></i>Apply filters</button>
        </div>
      </form>
    </section>

    <c:choose>
      <c:when test="${not empty errors}">
        <div class="alert alert-warning d-flex gap-2"><i class="bi bi-exclamation-triangle" aria-hidden="true"></i><div>Please fix the dates: &ldquo;From&rdquo; must be on or before &ldquo;To&rdquo;.</div></div>
      </c:when>
      <c:otherwise>
        <div class="row row-cols-1 row-cols-sm-3 g-3 mb-3">
          <div class="col"><div class="sum-chip"><i class="bi bi-list-check" style="background:var(--vrs-primary-soft);color:var(--vrs-primary)" aria-hidden="true"></i><div><div class="v"><c:out value="${total}" /></div><div class="l">Total reservations</div></div></div></div>
          <div class="col"><div class="sum-chip"><i class="bi bi-check2-circle" style="background:#d1e7dd;color:#146c43" aria-hidden="true"></i><div><div class="v"><c:out value="${approved}" /></div><div class="l">Approved</div></div></div></div>
          <div class="col"><div class="sum-chip"><i class="bi bi-clock-history" style="background:#fff3cd;color:#997404" aria-hidden="true"></i><div><div class="v"><c:out value="${hours}" /> h</div><div class="l">Total booked hours (approved)</div></div></div></div>
        </div>

        <section class="vrs-card" aria-label="Report results">
          <div class="table-responsive">
            <table class="table vrs-table table-stack table-hover" id="reportTable">
              <thead>
                <tr>
                  <c:set var="colCss" value="" />
                  <c:set var="col" value="id" /><c:set var="colLabel" value="ID" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="date" /><c:set var="colLabel" value="Date" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <th scope="col">Time</th>
                  <c:set var="col" value="venue" /><c:set var="colLabel" value="Venue" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="activity" /><c:set var="colLabel" value="Activity" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="applicant" /><c:set var="colLabel" value="Applicant" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="colCss" value="text-end" />
                  <c:set var="col" value="pax" /><c:set var="colLabel" value="Pax" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="col" value="hours" /><c:set var="colLabel" value="Hours" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                  <c:set var="colCss" value="" />
                  <c:set var="col" value="status" /><c:set var="colLabel" value="Status" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                </tr>
              </thead>
              <tbody>
                <c:forEach items="${rows}" var="r">
                  <tr>
                    <td data-label="ID" class="fw-semibold">#<c:out value="${r.id}" /></td>
                    <td data-label="Date" class="when"><c:out value="${r.dayLabel}" /></td>
                    <td data-label="Time" class="when"><c:out value="${r.timeRange}" /></td>
                    <td data-label="Venue"><span class="venue-code"><c:out value="${r.venueCode}" /></span></td>
                    <td data-label="Activity"><c:out value="${r.activityName}" /></td>
                    <td data-label="Applicant" class="when"><c:out value="${r.applicantName}" /></td>
                    <td data-label="Pax" class="text-end"><c:out value="${r.expectedAttendees}" /></td>
                    <td data-label="Hours" class="text-end"><c:out value="${r.hours}" /></td>
                    <td data-label="Status"><span class="status-badge status-${r.statusCss}"><i class="bi ${r.statusIcon}" aria-hidden="true"></i><c:out value="${r.status}" /></span></td>
                  </tr>
                </c:forEach>
                <c:if test="${empty rows}"><tr><td colspan="9" class="text-center text-muted-2 py-4"><i class="bi bi-search me-1" aria-hidden="true"></i>No reservations match these filters.</td></tr></c:if>
              </tbody>
            </table>
          </div>
          <div class="table-foot">
            <span>
              <c:choose>
                <c:when test="${total == 0}">Showing 0 reservations</c:when>
                <c:when test="${print}">All <c:out value="${total}" /> reservations</c:when>
                <c:otherwise>Showing <c:out value="${rangeFrom}" />&ndash;<c:out value="${rangeTo}" /> of <c:out value="${total}" /></c:otherwise>
              </c:choose>
            </span>
            <c:if test="${not print}">
              <nav aria-label="Report pages">
                <ul class="pagination pagination-sm">
                  <c:forEach begin="0" end="${pages + 1}" var="i">
                    <c:set var="target" value="${i == 0 ? page - 1 : (i == pages + 1 ? page + 1 : i)}" />
                    <c:set var="disabled" value="${(i == 0 and page == 1) or (i == pages + 1 and page == pages)}" />
                    <c:url var="pageUrl" value="/admin/reports">
                      <c:forEach items="${keepParams}" var="kp"><c:param name="${kp.key}" value="${kp.value}" /></c:forEach>
                      <c:param name="sort" value="${sort}" /><c:param name="dir" value="${dir}" /><c:param name="page" value="${target}" />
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
            </c:if>
          </div>
        </section>
        <p class="small text-muted-2 mt-3 no-print"><i class="bi bi-printer me-1" aria-hidden="true"></i>
          <strong>Download PDF / Print</strong> opens a print layout with every filtered row (no navigation) and the browser print dialog. Choose "Save as PDF" to get a file.</p>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
