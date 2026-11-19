<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.2a Venues, applicant home (Flow 2, steps 2.2–2.8).
     Request attributes: venues, keyword, minCapacity, date, dateLabel, today, errors, filtered, pendingCount. --%>
<c:set var="pageTitle" value="Find a venue" />
<c:set var="activeNav" value="venues" />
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
          <li class="breadcrumb-item active" aria-current="page">Find a venue</li>
        </ol>
      </nav>
      <h1>Find a venue</h1>
      <p class="lead-sm">Search active venues, then open one to check availability for your time slot.</p>
    </div>
    <a href="${ctx}/my-reservations" class="btn btn-outline-primary btn-sm">
      <i class="bi bi-calendar-check me-1" aria-hidden="true"></i>My Reservations
      <c:if test="${pendingCount > 0}"><span class="badge rounded-pill status-pending ms-1"><c:out value="${pendingCount}" /> pending</span></c:if>
    </a>
  </div>
</header>

<main class="py-4">
  <div class="container">

    <ol class="how-steps mb-4" aria-label="How booking works">
      <li><span class="n" aria-hidden="true">1</span><div><strong>Find a venue</strong><span>Filter by keyword, size and date.</span></div></li>
      <li><span class="n" aria-hidden="true">2</span><div><strong>Check availability</strong><span>See the day's schedule and pick a free slot.</span></div></li>
      <li><span class="n" aria-hidden="true">3</span><div><strong>Send your request</strong><span>An administrator approves or rejects it.</span></div></li>
    </ol>

    <section class="vrs-card filter-card mb-4" aria-labelledby="filterTitle">
      <h2 id="filterTitle" class="visually-hidden">Search filters</h2>
      <form class="needs-validation row g-3 align-items-start" novalidate action="${ctx}/venues" method="get">
        <div class="col-12 col-lg-5">
          <label for="keyword" class="form-label">Keyword</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-search" aria-hidden="true"></i></span>
            <input type="search" class="form-control" id="keyword" name="keyword" maxlength="60"
                   placeholder="Name, code, location or facility" value="<c:out value='${keyword}' />">
          </div>
        </div>
        <div class="col-6 col-lg-2">
          <label for="minCapacity" class="form-label">Min. capacity</label>
          <input type="number" class="form-control${not empty errors.minCapacity ? ' is-invalid' : ''}" id="minCapacity" name="minCapacity"
                 min="1" max="5000" step="1" placeholder="Any" aria-describedby="capFeedback" value="<c:out value='${minCapacity}' />">
          <div id="capFeedback" class="invalid-feedback">Capacity must be at least 1.</div>
        </div>
        <div class="col-6 col-lg-3">
          <label for="date" class="form-label">Date</label>
          <input type="date" class="form-control${not empty errors.date ? ' is-invalid' : ''}" id="date" name="date"
                 min="${today}" data-min-date="${today}" aria-describedby="dateFeedback" value="<c:out value='${date}' />">
          <div id="dateFeedback" class="invalid-feedback">Date cannot be in the past.</div>
        </div>
        <div class="col-12 col-lg-2">
          <span class="form-label d-none d-lg-block" aria-hidden="true">&nbsp;</span>
          <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary flex-grow-1"><i class="bi bi-funnel me-1" aria-hidden="true"></i>Search</button>
            <a class="btn btn-light border" href="${ctx}/venues" title="Clear filters" aria-label="Clear filters"><i class="bi bi-x-lg" aria-hidden="true"></i></a>
          </div>
        </div>
      </form>
    </section>

    <c:choose>
      <c:when test="${empty venues}">
        <section class="vrs-card empty-state" aria-live="polite">
          <div class="empty-icon"><i class="bi bi-search" aria-hidden="true"></i></div>
          <h2 class="h5 fw-bold">No venues match your filters</h2>
          <p class="text-muted-2 mb-3">Try a different keyword, lower the minimum capacity, or choose another date.</p>
          <a class="btn btn-outline-primary" href="${ctx}/venues"><i class="bi bi-arrow-counterclockwise me-1" aria-hidden="true"></i>Clear filters</a>
        </section>
      </c:when>
      <c:otherwise>
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
          <p class="mb-0" aria-live="polite">
            <strong><c:out value="${fn:length(venues)}" /></strong> active venue${fn:length(venues) == 1 ? '' : 's'} &middot; availability shown for
            <strong><c:out value="${dateLabel}" /></strong>
          </p>
          <span class="small text-muted-2"><i class="bi bi-sort-alpha-down me-1" aria-hidden="true"></i>Sorted by venue name &middot; inactive venues are not listed</span>
        </div>

        <div class="row row-cols-1 row-cols-md-2 row-cols-xl-3 g-4">
          <c:forEach items="${venues}" var="v">
            <div class="col">
              <article class="vrs-card venue-card">
                <div class="venue-top">
                  <div class="d-flex gap-3">
                    <span class="venue-icon"><i class="bi ${v.icon}" aria-hidden="true"></i></span>
                    <div>
                      <h2><c:out value="${v.name}" /></h2>
                      <span class="venue-code"><c:out value="${v.code}" /></span>
                    </div>
                  </div>
                </div>
                <div class="venue-body">
                  <ul class="meta-list">
                    <li><i class="bi bi-geo-alt" aria-hidden="true"></i><span><c:out value="${v.location}" /></span></li>
                    <li><i class="bi bi-people" aria-hidden="true"></i><span>Capacity <strong><c:out value="${v.capacity}" /></strong></span></li>
                    <c:if test="${not empty v.facilities}">
                      <li><i class="bi bi-tools" aria-hidden="true"></i><span><c:out value="${v.facilities}" /></span></li>
                    </c:if>
                  </ul>
                  <c:choose>
                    <c:when test="${empty v.busySlots}">
                      <div class="venue-day free"><i class="bi bi-check-circle" aria-hidden="true"></i>No bookings or blocks on this date</div>
                    </c:when>
                    <c:otherwise>
                      <div class="venue-day busy"><i class="bi bi-clock-history" aria-hidden="true"></i>
                        <span>Busy
                          <c:forEach items="${v.busySlots}" var="s" varStatus="st">
                            <c:out value="${s.timeRange}" /> (${s.blocked ? 'blocked' : 'booked'})${st.last ? '' : ' &middot; '}
                          </c:forEach>
                        </span>
                      </div>
                    </c:otherwise>
                  </c:choose>
                </div>
                <div class="venue-foot">
                  <span class="small text-muted-2 text-truncate"><c:out value="${v.description}" /></span>
                  <c:url var="detailUrl" value="/venues/detail"><c:param name="id" value="${v.id}" /><c:param name="date" value="${date}" /></c:url>
                  <a href="<c:out value='${detailUrl}' />" class="btn btn-primary btn-sm">Check availability<i class="bi bi-arrow-right ms-1" aria-hidden="true"></i></a>
                </div>
              </article>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
