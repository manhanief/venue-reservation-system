<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.2b Venue detail + availability check (Flow 2, steps 2.9–2.15).
     Attributes: venue, slot (SlotRequest), asked, errors, view (DayView), day, dayLabel, today. --%>
<c:set var="pageTitle" value="${venue.name}" />
<c:set var="activeNav" value="venues" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_applicant.jspf" %>

<c:url var="venuesUrl" value="/venues"><c:param name="date" value="${day}" /></c:url>
<header class="vrs-pagehead py-3">
  <div class="container d-flex flex-wrap align-items-end justify-content-between gap-3">
    <div>
      <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
          <li class="breadcrumb-item"><a href="${ctx}/venues"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Home</a></li>
          <li class="breadcrumb-item"><a href="<c:out value='${venuesUrl}' />">Find a venue</a></li>
          <li class="breadcrumb-item active" aria-current="page"><c:out value="${venue.name}" /></li>
        </ol>
      </nav>
      <div class="d-flex flex-wrap align-items-center gap-2">
        <h1><c:out value="${venue.name}" /></h1>
        <span class="venue-code"><c:out value="${venue.code}" /></span>
        <span class="active-badge text-bg-success"><i class="bi bi-check-circle me-1" aria-hidden="true"></i>Active</span>
      </div>
      <p class="lead-sm"><i class="bi bi-geo-alt me-1" aria-hidden="true"></i><c:out value="${venue.location}" /> &middot; Capacity <c:out value="${venue.capacity}" /></p>
    </div>
    <a href="<c:out value='${venuesUrl}' />" class="btn btn-light border btn-sm"><i class="bi bi-arrow-left me-1" aria-hidden="true"></i>Back to venues</a>
  </div>
</header>

<main class="py-4">
  <div class="container">
    <div class="row g-4">

      <div class="col-lg-7 d-flex flex-column gap-4">
        <section class="vrs-card" aria-labelledby="infoTitle">
          <div class="vrs-card-head d-flex align-items-center gap-2"><i class="bi bi-info-circle text-primary" aria-hidden="true"></i><h2 id="infoTitle" class="section-title">Venue information</h2></div>
          <div class="p-3 p-md-4">
            <c:if test="${not empty venue.description}"><p class="mb-3"><c:out value="${venue.description}" /></p></c:if>
            <dl class="summary-list">
              <div><dt><i class="bi bi-upc" aria-hidden="true"></i>Venue code</dt><dd><c:out value="${venue.code}" /></dd></div>
              <div><dt><i class="bi bi-geo-alt" aria-hidden="true"></i>Location</dt><dd><c:out value="${venue.location}" /></dd></div>
              <div><dt><i class="bi bi-people" aria-hidden="true"></i>Capacity</dt><dd><c:out value="${venue.capacity}" /> people</dd></div>
              <c:if test="${not empty venue.facilityList}">
                <div><dt><i class="bi bi-tools" aria-hidden="true"></i>Facilities</dt>
                  <dd class="fw-normal">
                    <ul class="list-unstyled mb-0 facility-grid">
                      <c:forEach items="${venue.facilityList}" var="f">
                        <li><i class="bi bi-check2 text-success me-1" aria-hidden="true"></i><c:out value="${f}" /></li>
                      </c:forEach>
                    </ul>
                  </dd>
                </div>
              </c:if>
            </dl>
          </div>
        </section>

        <section class="vrs-card" aria-labelledby="schedTitle">
          <div class="vrs-card-head d-flex flex-wrap align-items-center justify-content-between gap-2">
            <div class="d-flex align-items-center gap-2"><i class="bi bi-calendar3 text-primary" aria-hidden="true"></i>
              <h2 id="schedTitle" class="section-title">Schedule for <c:out value="${dayLabel}" /></h2></div>
            <div class="tl-legend">
              <span><i style="background:#6c757d"></i>Blocked</span>
              <span><i style="background:#198754"></i>Booked (approved)</span>
              <span><i style="border:2px dashed #1f4e79;background:#e8f0f8"></i>Your time</span>
            </div>
          </div>
          <div class="p-3 p-md-4">
            <div class="timeline" aria-hidden="true">
              <div class="tl-track">
                <c:forEach items="${view.timeline}" var="t">
                  <div class="tl-block ${t.css}" style="${t.style}"><c:out value="${t.label}" /></div>
                </c:forEach>
              </div>
              <div class="tl-ticks">
                <span style="left:0%;transform:none">08:00</span><span style="left:14.286%" class="tl-minor">10:00</span><span style="left:28.571%">12:00</span>
                <span style="left:42.857%" class="tl-minor">14:00</span><span style="left:57.143%">16:00</span><span style="left:71.429%" class="tl-minor">18:00</span>
                <span style="left:85.714%">20:00</span><span style="left:100%;transform:translateX(-100%)">22:00</span>
              </div>
            </div>
            <ul class="slot-list mt-2">
              <c:forEach items="${view.busy}" var="b">
                <li><span class="slot-time"><c:out value="${b.timeRange}" /></span>
                  <c:choose>
                    <c:when test="${b.blocked}"><span class="slot-tag blocked"><i class="bi bi-slash-circle me-1" aria-hidden="true"></i>Blocked</span></c:when>
                    <c:otherwise><span class="slot-tag booked"><i class="bi bi-check-circle me-1" aria-hidden="true"></i>Booked</span></c:otherwise>
                  </c:choose>
                  <span class="text-muted-2"><c:out value="${b.label}" /></span></li>
              </c:forEach>
              <c:if test="${empty view.busy}">
                <li class="text-success"><i class="bi bi-check-circle me-2" aria-hidden="true"></i>No bookings or blocked periods on this date.</li>
              </c:if>
            </ul>
            <p class="small text-muted-2 mb-0 mt-3"><i class="bi bi-info-circle me-1" aria-hidden="true"></i>
              Only approved bookings and blocked periods take a slot. Pending requests are not shown because they do not block the venue.</p>
          </div>
        </section>
      </div>

      <div class="col-lg-5">
        <section class="vrs-card sticky-lg" aria-labelledby="checkTitle">
          <div class="vrs-card-head d-flex align-items-center gap-2"><i class="bi bi-calendar2-check text-primary" aria-hidden="true"></i><h2 id="checkTitle" class="section-title">Check availability</h2></div>
          <div class="p-3 p-md-4">
            <form class="needs-validation" novalidate action="${ctx}/venues/detail" method="get">
              <input type="hidden" name="id" value="${venue.id}">
              <div class="row g-3">
                <div class="col-12">
                  <label for="date" class="form-label">Date<span class="req" aria-hidden="true">*</span></label>
                  <input type="date" class="form-control${not empty errors.date ? ' is-invalid' : ''}" id="date" name="date" required
                         min="${today}" data-min-date="${today}" value="<c:out value='${empty slot.dateText ? day : slot.dateText}' />">
                  <div class="invalid-feedback"><c:out value="${empty errors.date ? 'Choose today or a future date.' : errors.date}" /></div>
                </div>
                <div class="col-6">
                  <label for="start" class="form-label">Start time<span class="req" aria-hidden="true">*</span></label>
                  <input type="time" class="form-control${not empty errors.start ? ' is-invalid' : ''}" id="start" name="start" required
                         min="08:00" max="22:00" step="1800" value="<c:out value='${slot.startText}' />">
                  <div class="invalid-feedback"><c:out value="${empty errors.start ? 'Choose a start time between 08:00 and 22:00.' : errors.start}" /></div>
                </div>
                <div class="col-6">
                  <label for="end" class="form-label">End time<span class="req" aria-hidden="true">*</span></label>
                  <input type="time" class="form-control${not empty errors.end ? ' is-invalid' : ''}" id="end" name="end" required
                         min="08:00" max="22:00" step="1800" data-after="start" value="<c:out value='${slot.endText}' />">
                  <div class="invalid-feedback"><c:out value="${empty errors.end ? 'End time must be after the start time.' : errors.end}" /></div>
                </div>
                <div class="col-12">
                  <label for="attendees" class="form-label">Expected attendees<span class="req" aria-hidden="true">*</span></label>
                  <input type="number" class="form-control${not empty errors.attendees ? ' is-invalid' : ''}" id="attendees" name="attendees" required
                         min="1" max="${venue.capacity}" aria-describedby="attHelp" value="<c:out value='${slot.attendeesText}' />">
                  <div class="invalid-feedback"><c:out value="${empty errors.attendees ? 'Expected attendees must be between 1 and the venue capacity.' : errors.attendees}" /></div>
                  <div id="attHelp" class="form-text">Maximum <c:out value="${venue.capacity}" /> for this venue.</div>
                </div>
                <div class="col-12">
                  <button type="submit" class="btn btn-primary w-100"><i class="bi bi-search me-1" aria-hidden="true"></i>Check availability</button>
                </div>
              </div>
            </form>

            <div class="mt-4" aria-live="polite">
              <c:choose>
                <c:when test="${view.checked and not view.available}">
                  <c:set var="cf" value="${view.conflict}" />
                  <div class="result-box conflict">
                    <div class="result-title"><i class="bi bi-x-octagon-fill" aria-hidden="true"></i>NOT AVAILABLE</div>
                    <p class="mb-2 mt-1">Your time <strong><c:out value="${slot.timeLabel}" /></strong> on <c:out value="${slot.dateLabel}" /> overlaps
                      <c:choose>
                        <c:when test="${cf.blocked}">a <strong>blocked period (<c:out value="${cf.timeRange}" />, <c:out value="${cf.label}" />)</strong>.</c:when>
                        <c:otherwise>an <strong>approved booking (<c:out value="${cf.timeRange}" />)</strong>.</c:otherwise>
                      </c:choose></p>
                    <c:choose>
                      <c:when test="${not empty view.suggestions}">
                        <p class="small mb-2 fw-semibold">Free slots of the same length (<c:out value="${slot.hoursLabel}" /> h) on this date:</p>
                        <div class="d-flex flex-wrap gap-2 mb-3">
                          <c:forEach items="${view.suggestions}" var="s">
                            <c:url var="sugUrl" value="/venues/detail">
                              <c:param name="id" value="${venue.id}" /><c:param name="date" value="${slot.dateText}" />
                              <c:param name="start" value="${s[0]}" /><c:param name="end" value="${s[1]}" /><c:param name="attendees" value="${slot.attendeesText}" />
                            </c:url>
                            <a class="btn btn-sm btn-outline-success suggest-btn" href="<c:out value='${sugUrl}' />"><c:out value="${s[0]}" />&ndash;<c:out value="${s[1]}" /></a>
                          </c:forEach>
                        </div>
                      </c:when>
                      <c:otherwise><p class="small mb-3">No free slot of this length is left on this date. Try another date.</p></c:otherwise>
                    </c:choose>
                    <c:url var="againUrl" value="/venues/detail"><c:param name="id" value="${venue.id}" /><c:param name="date" value="${slot.dateText}" /></c:url>
                    <a class="btn btn-danger btn-sm" href="<c:out value='${againUrl}' />#start"><i class="bi bi-arrow-repeat me-1" aria-hidden="true"></i>Try another time</a>
                  </div>
                </c:when>
                <c:when test="${view.available}">
                  <c:url var="bookUrl" value="/reservations/new">
                    <c:param name="venueId" value="${venue.id}" /><c:param name="date" value="${slot.dateText}" />
                    <c:param name="start" value="${slot.startText}" /><c:param name="end" value="${slot.endText}" /><c:param name="attendees" value="${slot.attendeesText}" />
                  </c:url>
                  <div class="result-box available">
                    <div class="result-title"><i class="bi bi-check-circle-fill" aria-hidden="true"></i>AVAILABLE</div>
                    <p class="mb-3 mt-1"><c:out value="${venue.name}" /> is free on <strong><c:out value="${slot.dateLabel}" />, <c:out value="${slot.timeLabel}" /></strong>
                      for <strong><c:out value="${slot.attendees}" /></strong> attendees (capacity <c:out value="${venue.capacity}" />).</p>
                    <a href="<c:out value='${bookUrl}' />" class="btn btn-success w-100"><i class="bi bi-arrow-right-circle me-1" aria-hidden="true"></i>Continue to booking</a>
                    <p class="small text-muted-2 mb-0 mt-2">The slot is checked again when you submit and when an administrator approves.</p>
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="text-center text-muted-2 small border rounded-3 p-3">
                    <i class="bi bi-hourglass d-block fs-4 mb-1" aria-hidden="true"></i>
                    <c:choose>
                      <c:when test="${asked}">Please correct the highlighted fields, then check again.</c:when>
                      <c:otherwise>Enter a date, time and number of attendees, then press <strong>Check availability</strong>.</c:otherwise>
                    </c:choose>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>
          </div>
        </section>
      </div>
    </div>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
