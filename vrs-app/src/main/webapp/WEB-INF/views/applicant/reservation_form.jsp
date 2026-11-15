<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.3 Reservation form, steps 2 (details) and 3 (review) (Flow 2, steps 2.16–2.25).
     Attributes: venue, slot, step ("details"|"review"), activityName, purpose, errors, alert. --%>
<c:set var="pageTitle" value="New reservation" />
<c:set var="activeNav" value="venues" />
<c:url var="detailUrl" value="/venues/detail">
  <c:param name="id" value="${venue.id}" /><c:param name="date" value="${slot.dateText}" />
  <c:param name="start" value="${slot.startText}" /><c:param name="end" value="${slot.endText}" /><c:param name="attendees" value="${slot.attendeesText}" />
</c:url>
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_applicant.jspf" %>

<header class="vrs-pagehead py-3">
  <div class="container">
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="${ctx}/venues"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Home</a></li>
        <li class="breadcrumb-item"><a href="${ctx}/venues">Find a venue</a></li>
        <li class="breadcrumb-item"><a href="<c:out value='${detailUrl}' />"><c:out value="${venue.name}" /></a></li>
        <li class="breadcrumb-item active" aria-current="page">New reservation</li>
      </ol>
    </nav>
    <h1>New reservation request</h1>
    <p class="lead-sm">Tell the administrator what the venue is for. You can review everything before you submit.</p>
  </div>
</header>

<main class="py-4">
  <div class="container">

    <nav class="vrs-card px-3 py-3 mb-4" aria-label="Booking progress">
      <ol class="vrs-steps">
        <li class="done"><span class="num"><i class="bi bi-check-lg" aria-hidden="true"></i></span><span class="label">Choose slot</span></li>
        <c:choose>
          <c:when test="${step == 'review'}">
            <li class="done"><span class="num"><i class="bi bi-check-lg" aria-hidden="true"></i></span><span class="label">Details</span></li>
            <li class="current" aria-current="step"><span class="num">3</span><span class="label">Review</span></li>
          </c:when>
          <c:otherwise>
            <li class="current" aria-current="step"><span class="num">2</span><span class="label">Details</span></li>
            <li><span class="num">3</span><span class="label">Review</span></li>
          </c:otherwise>
        </c:choose>
      </ol>
    </nav>

    <div class="row g-4">
      <div class="col-lg-8">
        <c:choose>
          <%-- ===================== Step 2: Details ===================== --%>
          <c:when test="${step != 'review'}">
            <section class="vrs-card" aria-labelledby="detailsTitle">
              <div class="vrs-card-head"><h2 id="detailsTitle" class="section-title"><span class="text-muted-2 fw-normal">Step 2 of 3 &middot;</span> Activity details</h2></div>
              <div class="p-3 p-md-4">
                <c:if test="${not empty alert}">
                  <div class="alert alert-danger d-flex gap-2 align-items-start" role="alert">
                    <i class="bi bi-exclamation-octagon-fill mt-1" aria-hidden="true"></i>
                    <div><c:out value="${alert}" /></div>
                  </div>
                </c:if>

                <form class="needs-validation" novalidate action="${ctx}/reservations/new" method="post">
                  <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
                  <%@ include file="/WEB-INF/jspf/slot_fields.jspf" %>
                  <input type="hidden" name="step" value="review">

                  <div class="mb-3">
                    <label for="activity" class="form-label">Activity name<span class="req" aria-hidden="true">*</span></label>
                    <input type="text" class="form-control${not empty errors.activityName ? ' is-invalid' : ''}" id="activity" name="activityName"
                           required minlength="5" maxlength="150" aria-describedby="activityHelp" value="<c:out value='${activityName}' />">
                    <div class="invalid-feedback"><c:out value="${empty errors.activityName ? 'Activity name must be 5 to 150 characters.' : errors.activityName}" /></div>
                    <div id="activityHelp" class="form-text">Shown to the administrator and in your reservation list.</div>
                  </div>

                  <div class="mb-3">
                    <div class="d-flex justify-content-between align-items-end">
                      <label for="purpose" class="form-label">Purpose<span class="req" aria-hidden="true">*</span></label>
                      <span class="small text-muted-2" data-counter-for="purpose" aria-live="polite"></span>
                    </div>
                    <textarea class="form-control${not empty errors.purpose ? ' is-invalid' : ''}" id="purpose" name="purpose" rows="5"
                              required minlength="20" maxlength="500" aria-describedby="purposeHelp"><c:out value="${purpose}" /></textarea>
                    <div class="invalid-feedback"><c:out value="${empty errors.purpose ? 'Purpose must be 20 to 500 characters.' : errors.purpose}" /></div>
                    <div id="purposeHelp" class="form-text">Describe the activity, who will attend and any special set-up needed.</div>
                  </div>

                  <div class="d-flex gap-2 p-3 rounded-3 border bg-light small mb-4">
                    <i class="bi bi-info-circle text-primary" aria-hidden="true"></i>
                    <div>After you submit, the request is saved with status <span class="status-badge status-pending"><i class="bi bi-hourglass-split" aria-hidden="true"></i>Pending</span>.
                      A pending request does <strong>not</strong> reserve the slot. The venue is booked only when an administrator approves it.</div>
                  </div>

                  <div class="d-flex flex-wrap justify-content-between gap-2">
                    <a href="<c:out value='${detailUrl}' />" class="btn btn-light border"><i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Back</a>
                    <button type="submit" class="btn btn-primary">Review request<i class="bi bi-arrow-right ms-1" aria-hidden="true"></i></button>
                  </div>
                </form>
              </div>
            </section>
          </c:when>

          <%-- ===================== Step 3: Review ===================== --%>
          <c:otherwise>
            <section class="vrs-card" aria-labelledby="reviewTitle">
              <div class="vrs-card-head"><h2 id="reviewTitle" class="section-title"><span class="text-muted-2 fw-normal">Step 3 of 3 &middot;</span> Review your request</h2></div>
              <div class="p-3 p-md-4">
                <dl class="summary-list mb-3">
                  <div><dt><i class="bi bi-building" aria-hidden="true"></i>Venue</dt><dd><c:out value="${venue.name}" /> <span class="venue-code ms-1"><c:out value="${venue.code}" /></span></dd></div>
                  <div><dt><i class="bi bi-calendar3" aria-hidden="true"></i>Date</dt><dd><c:out value="${slot.dateLabel}" /></dd></div>
                  <div><dt><i class="bi bi-clock" aria-hidden="true"></i>Time</dt><dd><c:out value="${slot.timeLabel}" /> (<c:out value="${slot.hoursLabel}" /> hours)</dd></div>
                  <div><dt><i class="bi bi-people" aria-hidden="true"></i>Expected attendees</dt><dd><c:out value="${slot.attendees}" /> <span class="text-muted-2 fw-normal">of <c:out value="${venue.capacity}" /></span></dd></div>
                  <div><dt><i class="bi bi-card-heading" aria-hidden="true"></i>Activity name</dt><dd><c:out value="${activityName}" /></dd></div>
                  <div><dt><i class="bi bi-chat-left-text" aria-hidden="true"></i>Purpose</dt><dd class="fw-normal"><c:out value="${purpose}" /></dd></div>
                  <div><dt><i class="bi bi-flag" aria-hidden="true"></i>Status after submit</dt><dd><span class="status-badge status-pending"><i class="bi bi-hourglass-split" aria-hidden="true"></i>Pending</span></dd></div>
                </dl>
                <form id="reviewForm" action="${ctx}/reservations/new" method="post" class="d-flex flex-wrap justify-content-between gap-2">
                  <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
                  <%@ include file="/WEB-INF/jspf/slot_fields.jspf" %>
                  <input type="hidden" name="activityName" value="<c:out value='${activityName}' />">
                  <input type="hidden" name="purpose" value="<c:out value='${purpose}' />">
                  <button type="submit" name="step" value="edit" class="btn btn-light border"><i class="bi bi-pencil me-1" aria-hidden="true"></i>Edit details</button>
                  <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#confirmModal"><i class="bi bi-send me-1" aria-hidden="true"></i>Submit request</button>
                </form>
              </div>
            </section>

            <div class="modal fade" id="confirmModal" tabindex="-1" aria-labelledby="confirmTitle" aria-hidden="true">
              <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                  <div class="modal-header">
                    <h2 class="modal-title fs-5" id="confirmTitle"><i class="bi bi-send-check text-primary me-2" aria-hidden="true"></i>Submit this request?</h2>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                  </div>
                  <div class="modal-body">
                    <p class="mb-2"><strong><c:out value="${activityName}" /></strong></p>
                    <ul class="list-unstyled small mb-3">
                      <li><i class="bi bi-building me-2 text-muted-2" aria-hidden="true"></i><c:out value="${venue.name}" /> (<c:out value="${venue.code}" />)</li>
                      <li><i class="bi bi-calendar3 me-2 text-muted-2" aria-hidden="true"></i><c:out value="${slot.dateLabel}" />, <c:out value="${slot.timeLabel}" /></li>
                      <li><i class="bi bi-people me-2 text-muted-2" aria-hidden="true"></i><c:out value="${slot.attendees}" /> attendees</li>
                    </ul>
                    <div class="alert alert-warning small mb-0 d-flex gap-2">
                      <i class="bi bi-hourglass-split" aria-hidden="true"></i>
                      <div>Your request will be <strong>Pending</strong> until an administrator approves or rejects it. You can cancel it later from My Reservations.</div>
                    </div>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Go back</button>
                    <button type="submit" form="reviewForm" name="step" value="submit" class="btn btn-primary"><i class="bi bi-check2 me-1" aria-hidden="true"></i>Yes, submit request</button>
                  </div>
                </div>
              </div>
            </div>
          </c:otherwise>
        </c:choose>
      </div>

      <div class="col-lg-4">
        <aside class="vrs-card sticky-lg" aria-labelledby="slotTitle">
          <div class="vrs-card-head d-flex justify-content-between align-items-center">
            <h2 id="slotTitle" class="section-title">Your slot</h2>
            <a href="<c:out value='${detailUrl}' />" class="small"><i class="bi bi-pencil me-1" aria-hidden="true"></i>Change</a>
          </div>
          <div class="p-3">
            <dl class="summary-list">
              <div><dt><i class="bi bi-building" aria-hidden="true"></i>Venue</dt><dd><c:out value="${venue.name}" /><br><span class="venue-code"><c:out value="${venue.code}" /></span></dd></div>
              <div><dt><i class="bi bi-calendar3" aria-hidden="true"></i>Date</dt><dd><c:out value="${slot.dateLabel}" /></dd></div>
              <div><dt><i class="bi bi-clock" aria-hidden="true"></i>Time</dt><dd><c:out value="${slot.timeLabel}" /><br><span class="small text-muted-2 fw-normal"><c:out value="${slot.hoursLabel}" /> hours</span></dd></div>
              <div><dt><i class="bi bi-people" aria-hidden="true"></i>Attendees</dt><dd><c:out value="${slot.attendees}" /> <span class="small text-muted-2 fw-normal">/ <c:out value="${venue.capacity}" /> capacity</span></dd></div>
            </dl>
            <div class="result-box available py-2 px-3 mt-2 small">
              <i class="bi bi-check-circle-fill text-success me-1" aria-hidden="true"></i>Available when you checked. It is checked again on submit.
            </div>
          </div>
        </aside>
      </div>
    </div>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
