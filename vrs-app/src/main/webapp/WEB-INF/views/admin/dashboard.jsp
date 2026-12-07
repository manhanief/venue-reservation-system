<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.5a Admin dashboard (Flow 3, steps 3.2–3.3).
     Attributes: upcomingCount, approvedMonth, approvedHours, monthLabel, activeVenues, totalVenues,
     inactiveCodes, blockedCount, blocked, latest, thisWeek, todayLabel. --%>
<c:set var="pageTitle" value="Dashboard" />
<c:set var="activeNav" value="dashboard" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_admin.jspf" %>

<header class="vrs-pagehead py-3">
  <div class="container d-flex flex-wrap align-items-end justify-content-between gap-3">
    <div>
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
          <li class="breadcrumb-item"><a href="${ctx}/admin/dashboard"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Admin</a></li>
          <li class="breadcrumb-item active" aria-current="page">Dashboard</li>
        </ol>
      </nav>
      <h1>Dashboard</h1>
      <p class="lead-sm"><c:out value="${todayLabel}" /> &middot; what is booked and what is coming up.</p>
    </div>
    <a href="${ctx}/admin/bookings/new" class="btn btn-primary btn-sm"><i class="bi bi-calendar-plus me-1" aria-hidden="true"></i>Book for a user</a>
  </div>
</header>

<main class="py-4">
  <div class="container">

    <div class="row row-cols-2 row-cols-xl-4 g-2 g-sm-3 mb-4">
      <div class="col">
        <div class="vrs-card kpi-card kpi-upcoming">
          <div class="d-flex justify-content-between align-items-start">
            <div><div class="kpi-value"><c:out value="${upcomingCount}" /></div><div class="kpi-label mt-1">Upcoming bookings</div></div>
            <span class="kpi-icon"><i class="bi bi-calendar-check" aria-hidden="true"></i></span>
          </div>
          <div class="kpi-sub">Approved and not started yet</div>
          <a class="kpi-link" href="${ctx}/admin/bookings">View bookings <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
        </div>
      </div>
      <div class="col">
        <div class="vrs-card kpi-card kpi-approved">
          <div class="d-flex justify-content-between align-items-start">
            <div><div class="kpi-value"><c:out value="${approvedMonth}" /></div><div class="kpi-label mt-1">Approved this month</div></div>
            <span class="kpi-icon"><i class="bi bi-check2-circle" aria-hidden="true"></i></span>
          </div>
          <div class="kpi-sub"><c:out value="${monthLabel}" /> &middot; <c:out value="${approvedHours}" /> booked hours</div>
          <a class="kpi-link" href="${ctx}/admin/reports">Open report <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
        </div>
      </div>
      <div class="col">
        <div class="vrs-card kpi-card kpi-venues">
          <div class="d-flex justify-content-between align-items-start">
            <div><div class="kpi-value"><c:out value="${activeVenues}" /></div><div class="kpi-label mt-1">Active venues</div></div>
            <span class="kpi-icon"><i class="bi bi-buildings" aria-hidden="true"></i></span>
          </div>
          <div class="kpi-sub">of <c:out value="${totalVenues}" /> venues<c:if test="${not empty inactiveCodes}"> &middot; inactive: <c:out value="${inactiveCodes}" /></c:if></div>
          <a class="kpi-link" href="${ctx}/admin/venues">Manage venues <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
        </div>
      </div>
      <div class="col">
        <div class="vrs-card kpi-card kpi-blocked">
          <div class="d-flex justify-content-between align-items-start">
            <div><div class="kpi-value"><c:out value="${blockedCount}" /></div><div class="kpi-label mt-1">Upcoming blocked periods</div></div>
            <span class="kpi-icon"><i class="bi bi-slash-circle" aria-hidden="true"></i></span>
          </div>
          <div class="kpi-sub">
            <c:choose>
              <c:when test="${not empty blocked}">Next: <c:out value="${blocked[0].startLabel}" /> &middot; <c:out value="${blocked[0].venueCode}" /></c:when>
              <c:otherwise>None scheduled</c:otherwise>
            </c:choose>
          </div>
          <a class="kpi-link" href="${ctx}/admin/venues?tab=blocked">Manage blocked periods <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
        </div>
      </div>
    </div>

    <div class="row g-4">
      <div class="col-xl-8">
        <section class="vrs-card" aria-labelledby="latestTitle">
          <div class="vrs-card-head d-flex justify-content-between align-items-center">
            <h2 id="latestTitle" class="section-title"><i class="bi bi-clock-history text-primary me-2" aria-hidden="true"></i>Latest bookings</h2>
            <a href="${ctx}/admin/bookings" class="small fw-semibold">All upcoming <i class="bi bi-arrow-right" aria-hidden="true"></i></a>
          </div>
          <c:choose>
            <c:when test="${empty latest}">
              <p class="text-center text-muted-2 p-4 mb-0"><i class="bi bi-calendar fs-4 d-block mb-1" aria-hidden="true"></i>No bookings yet.</p>
            </c:when>
            <c:otherwise>
              <div class="table-responsive">
                <table class="table vrs-table table-stack table-hover">
                  <thead>
                    <tr><th scope="col">ID</th><th scope="col">Applicant</th><th scope="col">Activity &amp; venue</th><th scope="col">Date &amp; time</th><th scope="col" class="text-end">Pax</th><th scope="col">Status</th></tr>
                  </thead>
                  <tbody>
                    <c:forEach items="${latest}" var="r">
                      <tr>
                        <td data-label="ID" class="fw-semibold">#<c:out value="${r.id}" /></td>
                        <td data-label="Applicant"><c:out value="${r.applicantName}" /><div class="small text-muted-2">Booked <c:out value="${r.submittedShort}" /></div></td>
                        <td data-label="Activity &amp; venue"><span class="fw-semibold"><c:out value="${r.activityName}" /></span><div class="small"><span class="venue-code"><c:out value="${r.venueCode}" /></span> <c:out value="${r.venueName}" /></div></td>
                        <td data-label="Date &amp; time" class="when"><c:out value="${r.dayLabel}" /><div class="small text-muted-2"><c:out value="${r.timeRange}" /></div></td>
                        <td data-label="Pax" class="text-end"><c:out value="${r.expectedAttendees}" /></td>
                        <td data-label="Status"><span class="status-badge status-${r.statusCss}"><i class="bi ${r.statusIcon}" aria-hidden="true"></i><c:out value="${r.status}" /></span>
                          <c:if test="${r.bookedByAdmin or r.cancelledByAdmin}"><span class="muted-reason">${r.cancelledByAdmin ? 'Cancelled by admin' : 'Booked by admin'}</span></c:if></td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </c:otherwise>
          </c:choose>
        </section>
      </div>

      <div class="col-xl-4 d-flex flex-column gap-4">
        <section class="vrs-card" aria-labelledby="blkTitle">
          <div class="vrs-card-head d-flex justify-content-between align-items-center">
            <h2 id="blkTitle" class="section-title"><i class="bi bi-slash-circle text-secondary me-2" aria-hidden="true"></i>Upcoming blocked periods</h2>
            <a href="${ctx}/admin/venues?tab=blocked" class="small fw-semibold">Manage</a>
          </div>
          <ul class="mini-list">
            <c:forEach items="${blocked}" var="b">
              <li><span class="date-tile"><span class="d"><c:out value="${b.dayOfMonth}" /></span><span class="m"><c:out value="${b.month}" /></span></span>
                <div><div class="fw-semibold"><c:out value="${b.reason}" /></div><div class="small text-muted-2"><span class="venue-code"><c:out value="${b.venueCode}" /></span> <c:out value="${b.timeRange}" /></div></div></li>
            </c:forEach>
            <c:if test="${empty blocked}"><li class="text-muted-2 small">No upcoming blocked periods.</li></c:if>
          </ul>
        </section>

        <section class="vrs-card" aria-labelledby="nextTitle">
          <div class="vrs-card-head"><h2 id="nextTitle" class="section-title"><i class="bi bi-calendar-check text-success me-2" aria-hidden="true"></i>Approved bookings in the next 7 days</h2></div>
          <ul class="mini-list">
            <c:forEach items="${thisWeek}" var="r">
              <li><span class="date-tile"><span class="d"><c:out value="${r.start.dayOfMonth}" /></span><span class="m"><c:out value="${r.monthShort}" /></span></span>
                <div><div class="fw-semibold"><c:out value="${r.activityName}" /></div><div class="small text-muted-2"><span class="venue-code"><c:out value="${r.venueCode}" /></span> <c:out value="${r.timeRange}" /> &middot; <c:out value="${r.applicantName}" /></div></div></li>
            </c:forEach>
            <c:if test="${empty thisWeek}"><li class="text-muted-2 small">No approved bookings in the next 7 days.</li></c:if>
          </ul>
        </section>
      </div>
    </div>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
