<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.5d Book for a user (Flow 3a, steps 3a.7–3a.12). The booking is Approved at once.
     When the time is already booked, the form lists those bookings and asks for a reason before replacing them.
     Attributes: applicants, venues, form (map of typed values), errors, alert, clashes, today. --%>
<c:set var="pageTitle" value="Book for a user" />
<c:set var="activeNav" value="bookings" />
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
        <li class="breadcrumb-item"><a href="${ctx}/admin/bookings">Bookings</a></li>
        <li class="breadcrumb-item active" aria-current="page">Book for a user</li>
      </ol>
    </nav>
    <h1>Book for a user</h1>
    <p class="lead-sm">Book a venue on behalf of an applicant. The booking is approved at once and appears in their My Reservations.</p>
  </div>
</header>

<main class="py-4">
  <div class="container" style="max-width: 860px;">
    <c:set var="hasClash" value="${not empty clashes}" />

    <c:if test="${not empty alert}">
      <div class="alert ${hasClash ? 'alert-warning' : 'alert-danger'} d-flex gap-2 align-items-start" role="alert">
        <i class="bi ${hasClash ? 'bi-exclamation-triangle-fill' : 'bi-exclamation-octagon-fill'} mt-1" aria-hidden="true"></i>
        <div><c:out value="${alert}" /></div>
      </div>
    </c:if>

    <form class="vrs-card p-3 p-md-4 needs-validation" novalidate action="${ctx}/admin/bookings/new" method="post">
      <%@ include file="/WEB-INF/jspf/csrf.jspf" %>

      <h2 class="section-title mb-3"><i class="bi bi-person me-2 text-primary" aria-hidden="true"></i>Who and where</h2>
      <div class="row g-3 mb-4">
        <div class="col-md-6">
          <label for="applicantId" class="form-label">Applicant<span class="req" aria-hidden="true">*</span></label>
          <select class="form-select${not empty errors.applicantId ? ' is-invalid' : ''}" id="applicantId" name="applicantId" required>
            <option value="">Choose an applicant...</option>
            <c:forEach items="${applicants}" var="u">
              <option value="${u.id}" ${form.applicantId == u.id.toString() ? 'selected' : ''}><c:out value="${u.fullName}" /> (<c:out value="${u.email}" />)</option>
            </c:forEach>
          </select>
          <div class="invalid-feedback"><c:out value="${empty errors.applicantId ? 'Choose the applicant this booking is for.' : errors.applicantId}" /></div>
        </div>
        <div class="col-md-6">
          <label for="venueId" class="form-label">Venue<span class="req" aria-hidden="true">*</span></label>
          <select class="form-select${not empty errors.venueId ? ' is-invalid' : ''}" id="venueId" name="venueId" required>
            <option value="">Choose a venue...</option>
            <c:forEach items="${venues}" var="v">
              <option value="${v.id}" ${form.venueId == v.id.toString() ? 'selected' : ''}><c:out value="${v.code}" /> &middot; <c:out value="${v.name}" /> (up to <c:out value="${v.capacity}" />)</option>
            </c:forEach>
          </select>
          <div class="invalid-feedback"><c:out value="${empty errors.venueId ? 'Choose a venue.' : errors.venueId}" /></div>
        </div>
      </div>

      <h2 class="section-title mb-3"><i class="bi bi-clock me-2 text-primary" aria-hidden="true"></i>When</h2>
      <div class="row g-3 mb-4">
        <div class="col-sm-6 col-md-3">
          <label for="date" class="form-label">Date<span class="req" aria-hidden="true">*</span></label>
          <input type="date" class="form-control${not empty errors.date ? ' is-invalid' : ''}" id="date" name="date" required
                 min="${today}" data-min-date="${today}" value="<c:out value='${form.date}' />">
          <div class="invalid-feedback"><c:out value="${empty errors.date ? 'Choose today or a future date.' : errors.date}" /></div>
        </div>
        <div class="col-6 col-md-3">
          <label for="start" class="form-label">Start<span class="req" aria-hidden="true">*</span></label>
          <input type="time" class="form-control${not empty errors.start ? ' is-invalid' : ''}" id="start" name="start" required
                 min="08:00" max="22:00" value="<c:out value='${form.start}' />">
          <div class="invalid-feedback"><c:out value="${empty errors.start ? 'Start time is required (08:00 to 22:00).' : errors.start}" /></div>
        </div>
        <div class="col-6 col-md-3">
          <label for="end" class="form-label">End<span class="req" aria-hidden="true">*</span></label>
          <input type="time" class="form-control${not empty errors.end ? ' is-invalid' : ''}" id="end" name="end" required
                 min="08:00" max="22:00" data-after="start" value="<c:out value='${form.end}' />">
          <div class="invalid-feedback"><c:out value="${empty errors.end ? 'End time must be after the start time.' : errors.end}" /></div>
        </div>
        <div class="col-sm-6 col-md-3">
          <label for="attendees" class="form-label">Attendees<span class="req" aria-hidden="true">*</span></label>
          <input type="number" class="form-control${not empty errors.attendees ? ' is-invalid' : ''}" id="attendees" name="attendees" required
                 min="1" max="5000" value="<c:out value='${form.attendees}' />">
          <div class="invalid-feedback"><c:out value="${empty errors.attendees ? 'Enter at least 1, up to the venue capacity.' : errors.attendees}" /></div>
        </div>
      </div>

      <h2 class="section-title mb-3"><i class="bi bi-card-text me-2 text-primary" aria-hidden="true"></i>What</h2>
      <div class="mb-3">
        <label for="activityName" class="form-label">Activity name<span class="req" aria-hidden="true">*</span></label>
        <input type="text" class="form-control${not empty errors.activityName ? ' is-invalid' : ''}" id="activityName" name="activityName"
               required minlength="5" maxlength="150" value="<c:out value='${form.activityName}' />">
        <div class="invalid-feedback"><c:out value="${empty errors.activityName ? 'Activity name must be 5 to 150 characters.' : errors.activityName}" /></div>
      </div>
      <div class="mb-4">
        <div class="d-flex justify-content-between align-items-end">
          <label for="purpose" class="form-label">Purpose<span class="req" aria-hidden="true">*</span></label>
          <span class="small text-muted-2" data-counter-for="purpose" aria-live="polite"></span>
        </div>
        <textarea class="form-control${not empty errors.purpose ? ' is-invalid' : ''}" id="purpose" name="purpose" rows="3"
                  required maxlength="500" data-min-letters="3"><c:out value="${form.purpose}" /></textarea>
        <div class="invalid-feedback"><c:out value="${empty errors.purpose ? 'Purpose needs at least 3 letters.' : errors.purpose}" /></div>
        <div class="form-text">At least 3 letters, e.g. "Town hall meeting".</div>
      </div>

      <c:if test="${hasClash}">
        <div class="border border-danger-subtle rounded-3 p-3 mb-4" style="background: var(--vrs-rejected-bg);">
          <h2 class="section-title mb-2 text-danger"><i class="bi bi-calendar-x me-2" aria-hidden="true"></i>${fn:length(clashes) == 1 ? 'This booking will be cancelled' : 'These bookings will be cancelled'}</h2>
          <ul class="list-unstyled mb-3">
            <c:forEach items="${clashes}" var="x">
              <li class="d-flex gap-2 py-1">
                <input type="hidden" name="confirmId" value="${x.id}">
                <span class="fw-semibold">#<c:out value="${x.id}" /></span>
                <span><c:out value="${x.activityName}" /> &middot; <c:out value="${x.applicantName}" />
                  <span class="text-muted-2">(<c:out value="${x.dayLabel}" />, <c:out value="${x.timeRange}" />)</span></span>
              </li>
            </c:forEach>
          </ul>
          <div class="d-flex justify-content-between align-items-end">
            <label for="replaceReason" class="form-label">Reason for the applicant${fn:length(clashes) == 1 ? '' : 's'}<span class="req" aria-hidden="true">*</span></label>
            <span class="small text-muted-2" data-counter-for="replaceReason"></span>
          </div>
          <textarea class="form-control" id="replaceReason" name="replaceReason" rows="2" required minlength="5" maxlength="255"
                    placeholder="e.g. The hall is needed for the Dean's town hall. Sorry, please book another time."><c:out value="${form.replaceReason}" /></textarea>
          <div class="invalid-feedback">Please give a reason the applicant will see (at least 5 characters).</div>
          <div class="form-text">They see <strong>Cancelled by administrator</strong> and this reason in My Reservations.</div>
        </div>
      </c:if>

      <div class="d-flex flex-wrap justify-content-end gap-2">
        <a class="btn btn-light border" href="${ctx}/admin/bookings">Back</a>
        <c:choose>
          <c:when test="${hasClash}">
            <button type="submit" class="btn btn-danger"><i class="bi bi-arrow-repeat me-1" aria-hidden="true"></i>Cancel ${fn:length(clashes)} booking${fn:length(clashes) == 1 ? '' : 's'} and book</button>
          </c:when>
          <c:otherwise>
            <button type="submit" class="btn btn-primary"><i class="bi bi-calendar-plus me-1" aria-hidden="true"></i>Book now</button>
          </c:otherwise>
        </c:choose>
      </div>
    </form>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
