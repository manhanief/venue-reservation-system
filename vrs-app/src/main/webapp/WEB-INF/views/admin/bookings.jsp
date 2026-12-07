<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.5b Bookings: upcoming Approved bookings, admin Cancel with a reason (Flow 3a, steps 3a.1–3a.6).
     Attributes: bookings, q, cancelBooking, cancelError, cancelReason. --%>
<c:set var="pageTitle" value="Bookings" />
<c:set var="activeNav" value="bookings" />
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
          <li class="breadcrumb-item active" aria-current="page">Bookings</li>
        </ol>
      </nav>
      <h1>Bookings</h1>
      <p class="lead-sm">Every booking is approved as soon as the time is free. Here you can see what is coming up,
        cancel a booking when the venue is needed for something more important, or book for a user.</p>
    </div>
    <a href="${ctx}/admin/bookings/new" class="btn btn-primary btn-sm"><i class="bi bi-calendar-plus me-1" aria-hidden="true"></i>Book for a user</a>
  </div>
</header>

<main class="py-4">
  <div class="container">

    <form class="d-flex flex-wrap gap-2 mb-3" action="${ctx}/admin/bookings" method="get" role="search">
      <div class="input-group" style="max-width: 420px;">
        <span class="input-group-text"><i class="bi bi-search" aria-hidden="true"></i></span>
        <input type="search" class="form-control" name="q" maxlength="60" placeholder="Search activity, applicant or venue code"
               aria-label="Search bookings" value="<c:out value='${q}' />">
        <button class="btn btn-outline-primary" type="submit">Search</button>
      </div>
      <c:if test="${not empty q}"><a class="btn btn-light border" href="${ctx}/admin/bookings">Clear</a></c:if>
    </form>

    <section class="vrs-card" aria-labelledby="listTitle">
      <div class="vrs-card-head d-flex justify-content-between align-items-center">
        <h2 id="listTitle" class="section-title">Upcoming bookings <span class="badge rounded-pill text-bg-light border ms-1"><c:out value="${fn:length(bookings)}" /></span></h2>
        <span class="small text-muted-2">Soonest first</span>
      </div>
      <c:choose>
        <c:when test="${empty bookings}">
          <div class="empty-state">
            <div class="empty-icon"><i class="bi bi-calendar" aria-hidden="true"></i></div>
            <h3 class="h6 fw-bold"><c:out value="${empty q ? 'No upcoming bookings' : 'No booking matches your search'}" /></h3>
            <p class="text-muted-2 mb-0 small">New bookings appear here as soon as applicants make them.</p>
          </div>
        </c:when>
        <c:otherwise>
          <div class="table-responsive">
            <table class="table vrs-table table-stack table-hover">
              <thead>
                <tr><th scope="col">ID</th><th scope="col">Activity</th><th scope="col">Applicant</th><th scope="col">Venue</th>
                  <th scope="col">Date &amp; time</th><th scope="col" class="text-end">Pax</th><th scope="col" class="text-end">Action</th></tr>
              </thead>
              <tbody>
                <c:forEach items="${bookings}" var="r">
                  <tr>
                    <td data-label="ID" class="fw-semibold">#<c:out value="${r.id}" /></td>
                    <td data-label="Activity"><span class="fw-semibold"><c:out value="${r.activityName}" /></span>
                      <c:if test="${r.bookedByAdmin}"><span class="muted-reason"><i class="bi bi-person-gear me-1" aria-hidden="true"></i>Booked by administrator</span></c:if></td>
                    <td data-label="Applicant"><c:out value="${r.applicantName}" /><div class="small text-muted-2"><c:out value="${r.applicantEmail}" /></div></td>
                    <td data-label="Venue"><span class="venue-code"><c:out value="${r.venueCode}" /></span><div class="small text-muted-2"><c:out value="${r.venueName}" /></div></td>
                    <td data-label="Date &amp; time" class="when"><c:out value="${r.dayLabel}" /><div class="small text-muted-2"><c:out value="${r.timeRange}" /></div></td>
                    <td data-label="Pax" class="text-end"><c:out value="${r.expectedAttendees}" /></td>
                    <td data-label="Action" class="text-end">
                      <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal" data-bs-target="#cancelBookingModal"
                              data-fill="<c:out value='${r.adminCancelJson}' />"><i class="bi bi-x-circle me-1" aria-hidden="true"></i>Cancel</button>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>
    <p class="small text-muted-2 mt-3 mb-0"><i class="bi bi-info-circle me-1" aria-hidden="true"></i>
      Cancelling frees the time at once. The applicant sees <strong>Cancelled by administrator</strong> and your reason in My Reservations.</p>
  </div>
</main>

<%-- Cancel modal: reason REQUIRED (shown to the applicant) --%>
<div class="modal fade" id="cancelBookingModal" tabindex="-1" aria-labelledby="cbTitle" aria-hidden="true" data-fillable ${not empty cancelError ? 'data-open-on-load' : ''}>
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <form action="${ctx}/admin/bookings" method="post" class="needs-validation" novalidate>
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="cancel">
        <input type="hidden" name="reservationId" value="${cancelBooking.id}">
        <div class="modal-header">
          <h2 class="modal-title fs-5" id="cbTitle"><i class="bi bi-x-octagon text-danger me-2" aria-hidden="true"></i>Cancel booking <span data-text="bid">#<c:out value="${cancelBooking.id}" /></span>?</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <div class="p-3 rounded-3 bg-light border small mb-3">
            <div class="fw-semibold" data-text="bactivity"><c:out value="${cancelBooking.activityName}" /></div>
            <div class="text-muted-2"><span data-text="bwho"><c:out value="${cancelBooking.applicantName}" /></span></div>
            <div class="text-muted-2" data-text="bwhen"><c:if test="${not empty cancelBooking}"><c:out value="${cancelBooking.venueCode} · ${cancelBooking.dayLabel} · ${cancelBooking.timeRange}" /></c:if></div>
          </div>
          <div class="d-flex justify-content-between align-items-end">
            <label for="cbReason" class="form-label">Reason for the applicant<span class="req" aria-hidden="true">*</span></label>
            <span class="small text-muted-2" data-counter-for="cbReason"></span>
          </div>
          <textarea class="form-control${not empty cancelError ? ' is-invalid' : ''}" id="cbReason" name="cancelReason" rows="3" required minlength="5" maxlength="255"
                    placeholder="e.g. The hall is needed for the Dean's town hall. Sorry, please book another time."><c:out value="${cancelReason}" /></textarea>
          <div class="invalid-feedback"><c:out value="${empty cancelError ? 'Please give a reason the applicant will see (at least 5 characters).' : cancelError}" /></div>
          <div class="form-text text-danger"><i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i>This cannot be undone. The time becomes free for others.</div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Keep booking</button>
          <button type="submit" class="btn btn-danger"><i class="bi bi-x-circle me-1" aria-hidden="true"></i>Yes, cancel booking</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
