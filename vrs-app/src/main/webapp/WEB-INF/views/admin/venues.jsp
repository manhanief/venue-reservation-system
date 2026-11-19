<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.6 Venues & blocked periods (Flow 3b: 3b.1–3b.12, Flow 3c: 3c.1–3c.12).
     Attributes: tab, venues, allVenues, blocked, q, sort, dir, showPast, keepParams, minDateTime, navPending,
     and after a failed save: venueForm/venueErrors/venueAlert or blockedForm/blockedErrors/blockedAlert + openModal. --%>
<c:set var="pageTitle" value="Venues & Blocked Periods" />
<c:set var="activeNav" value="venues" />
<c:set var="listPath" value="/admin/venues" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_admin.jspf" %>

<header class="vrs-pagehead pt-3">
  <div class="container">
    <nav aria-label="breadcrumb">
      <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="${ctx}/admin/dashboard"><i class="bi bi-house-door me-1" aria-hidden="true"></i>Admin</a></li>
        <li class="breadcrumb-item"><a href="${ctx}/admin/venues">Venues &amp; Blocked Periods</a></li>
        <li class="breadcrumb-item active" aria-current="page">${tab == 'blocked' ? 'Blocked periods' : 'Venues'}</li>
      </ol>
    </nav>
    <h1>Venues &amp; blocked periods</h1>
    <p class="lead-sm mb-3">Add and edit venues, deactivate venues that can no longer be booked, and block times for exams or maintenance.</p>
    <ul class="nav vrs-tabs">
      <li class="nav-item"><a class="nav-link${tab == 'venues' ? ' active' : ''}" ${tab == 'venues' ? 'aria-current="page"' : ''} href="${ctx}/admin/venues">
        <i class="bi bi-buildings" aria-hidden="true"></i>Venues <span class="count"><c:out value="${fn:length(allVenues)}" /></span></a></li>
      <li class="nav-item"><a class="nav-link${tab == 'blocked' ? ' active' : ''}" ${tab == 'blocked' ? 'aria-current="page"' : ''} href="${ctx}/admin/venues?tab=blocked">
        <i class="bi bi-slash-circle" aria-hidden="true"></i>Blocked periods <span class="count"><c:out value="${fn:length(blocked)}" /></span></a></li>
    </ul>
  </div>
</header>

<main class="py-4">
  <div class="container">
  <c:choose>
    <%-- ===================== VENUES TAB ===================== --%>
    <c:when test="${tab == 'venues'}">
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <form action="${ctx}/admin/venues" method="get" role="search" class="m-0" style="max-width: 360px; width: 100%;">
          <div class="input-group">
            <span class="input-group-text bg-white"><i class="bi bi-search" aria-hidden="true"></i></span>
            <input type="search" class="form-control" name="q" maxlength="60" placeholder="Search code, name or location" aria-label="Search venues" value="<c:out value='${q}' />">
            <button class="btn btn-outline-primary" type="submit">Search</button>
          </div>
        </form>
        <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#venueModal" data-title="Add venue"
                data-fill='{"venueId":"","code":"","name":"","location":"","capacity":"","facilities":"","description":"","active":"true"}'>
          <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Add venue</button>
      </div>
      <section class="vrs-card" aria-label="Venues">
        <div class="table-responsive">
          <table class="table vrs-table table-stack table-hover">
            <thead>
              <tr>
                <c:set var="col" value="code" /><c:set var="colLabel" value="Code" /><c:set var="colCss" value="" />
                <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                <c:set var="col" value="name" /><c:set var="colLabel" value="Name" />
                <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                <th scope="col">Location</th>
                <c:set var="col" value="capacity" /><c:set var="colLabel" value="Capacity" /><c:set var="colCss" value="text-end" />
                <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                <th scope="col">Facilities</th>
                <c:set var="col" value="status" /><c:set var="colLabel" value="Status" /><c:set var="colCss" value="" />
                <%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
                <th scope="col" class="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach items="${venues}" var="v">
                <tr class="${v.active ? '' : 'row-inactive'}">
                  <td data-label="Code"><span class="venue-code"><c:out value="${v.code}" /></span></td>
                  <td data-label="Name" class="fw-semibold text-body"><c:out value="${v.name}" /></td>
                  <td data-label="Location"><c:out value="${v.location}" /></td>
                  <td data-label="Capacity" class="text-end"><c:out value="${v.capacity}" /></td>
                  <td data-label="Facilities" class="small" style="min-width:200px"><c:out value="${v.facilities}" /></td>
                  <td data-label="Status">
                    <c:choose>
                      <c:when test="${v.active}"><span class="active-badge text-bg-success"><i class="bi bi-check-circle me-1" aria-hidden="true"></i>Active</span></c:when>
                      <c:otherwise><span class="active-badge text-bg-secondary"><i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Inactive</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td data-label="Actions" class="text-end text-nowrap">
                    <button type="button" class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#venueModal"
                            data-title="Edit venue <c:out value='${v.code}' />" data-fill="<c:out value='${v.editJson}' />"><i class="bi bi-pencil me-1" aria-hidden="true"></i>Edit</button>
                    <c:choose>
                      <c:when test="${v.active}">
                        <button type="button" class="btn btn-sm btn-outline-warning" data-bs-toggle="modal" data-bs-target="#deactivateModal"
                                data-fill="<c:out value='${v.deactivateJson}' />">
                          <i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Deactivate</button>
                      </c:when>
                      <c:otherwise>
                        <form method="post" action="${ctx}/admin/venues" class="d-inline">
                          <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
                          <input type="hidden" name="action" value="reactivate"><input type="hidden" name="venueId" value="${v.id}">
                          <button type="submit" class="btn btn-sm btn-outline-success"><i class="bi bi-play-circle me-1" aria-hidden="true"></i>Reactivate</button>
                        </form>
                      </c:otherwise>
                    </c:choose>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty venues}"><tr><td colspan="7" class="text-center text-muted-2 py-4">No venue matches "<c:out value='${q}' />".</td></tr></c:if>
            </tbody>
          </table>
        </div>
        <div class="table-foot">
          <span>Showing <c:out value="${fn:length(venues)}" /> of <c:out value="${fn:length(allVenues)}" /> venues</span>
        </div>
      </section>
      <p class="small text-muted-2 mt-3"><i class="bi bi-info-circle me-1" aria-hidden="true"></i>Deactivating is a soft delete: the venue is hidden from search and cannot be booked, but its reservations stay in reports.</p>
    </c:when>

    <%-- ===================== BLOCKED PERIODS TAB ===================== --%>
    <c:otherwise>
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div class="d-flex flex-wrap align-items-center gap-3">
          <p class="mb-0 text-muted-2 small"><i class="bi bi-info-circle me-1" aria-hidden="true"></i>A blocked period cannot overlap an <strong>approved</strong> reservation of the same venue.</p>
          <a class="small" href="${ctx}/admin/venues?tab=blocked${showPast ? '' : '&amp;past=1'}">${showPast ? 'Hide past periods' : 'Show past periods too'}</a>
        </div>
        <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#blockedModal" data-title="Add blocked period"
                data-fill='{"blockedId":"","venueId":"","start":"","end":"","reason":""}'>
          <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Add blocked period</button>
      </div>
      <section class="vrs-card" aria-label="Blocked periods">
        <div class="table-responsive">
          <table class="table vrs-table table-stack table-hover">
            <thead>
              <tr><th scope="col">ID</th><th scope="col">Venue</th><th scope="col">From</th><th scope="col">To</th><th scope="col">Reason</th><th scope="col">Created by</th><th scope="col" class="text-end">Actions</th></tr>
            </thead>
            <tbody>
              <c:forEach items="${blocked}" var="b">
                <tr class="${b.past ? 'row-inactive' : ''}">
                  <td data-label="ID" class="fw-semibold">#<c:out value="${b.id}" /></td>
                  <td data-label="Venue"><span class="venue-code"><c:out value="${b.venueCode}" /></span></td>
                  <td data-label="From" class="when"><c:out value="${b.startDay}" /><div class="small text-muted-2"><c:out value="${b.startTime}" /></div></td>
                  <td data-label="To" class="when"><c:out value="${b.endDay}" /><div class="small text-muted-2"><c:out value="${b.endTime}" /></div></td>
                  <td data-label="Reason"><c:out value="${b.reason}" /></td>
                  <td data-label="Created by" class="small"><c:out value="${b.createdBy}" /></td>
                  <td data-label="Actions" class="text-end text-nowrap">
                    <button type="button" class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#blockedModal"
                            data-title="Edit blocked period #${b.id}" data-fill="<c:out value='${b.editJson}' />"><i class="bi bi-pencil me-1" aria-hidden="true"></i>Edit</button>
                    <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal" data-bs-target="#deleteModal"
                            data-fill="<c:out value='${b.deleteJson}' />"><i class="bi bi-trash3 me-1" aria-hidden="true"></i>Delete</button>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty blocked}"><tr><td colspan="7" class="text-center text-muted-2 py-4">No upcoming blocked periods.</td></tr></c:if>
            </tbody>
          </table>
        </div>
        <div class="table-foot"><span>Showing <c:out value="${fn:length(blocked)}" /> ${showPast ? '' : 'upcoming '}blocked period${fn:length(blocked) == 1 ? '' : 's'}</span></div>
      </section>
    </c:otherwise>
  </c:choose>
  </div>
</main>

<%-- ===== Add / Edit venue ===== --%>
<c:set var="vf" value="${venueForm}" />
<div class="modal fade" id="venueModal" tabindex="-1" aria-labelledby="vmTitle" aria-hidden="true" data-fillable ${openModal == 'venueModal' ? 'data-open-on-load' : ''}>
  <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
    <div class="modal-content">
      <form class="needs-validation" novalidate action="${ctx}/admin/venues" method="post">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="saveVenue">
        <input type="hidden" name="venueId" value="<c:out value='${vf.venueId}' />">
        <div class="modal-header">
          <h2 class="modal-title fs-5 js-title" id="vmTitle"><c:out value="${vf.edit ? 'Edit venue' : 'Add venue'}" /></h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <c:if test="${not empty venueAlert}">
            <div class="alert alert-danger small d-flex gap-2 js-server-alert" role="alert"><i class="bi bi-exclamation-octagon-fill" aria-hidden="true"></i><div><c:out value="${venueAlert}" /></div></div>
          </c:if>
          <div class="row g-3">
            <div class="col-md-4">
              <label for="vmCode" class="form-label">Venue code<span class="req" aria-hidden="true">*</span></label>
              <input type="text" class="form-control text-uppercase${not empty venueErrors.code ? ' is-invalid' : ''}" id="vmCode" name="code" required maxlength="20"
                     pattern="^[A-Za-z0-9\-]{2,20}$" aria-describedby="vmCodeHelp" value="<c:out value='${vf.code}' />">
              <div class="invalid-feedback"><c:out value="${empty venueErrors.code ? 'Use 2 to 20 letters, numbers or hyphens.' : venueErrors.code}" /></div>
              <div id="vmCodeHelp" class="form-text">Must be unique, e.g. BS-201.</div>
            </div>
            <div class="col-md-8">
              <label for="vmName" class="form-label">Venue name<span class="req" aria-hidden="true">*</span></label>
              <input type="text" class="form-control${not empty venueErrors.name ? ' is-invalid' : ''}" id="vmName" name="name" required maxlength="100" value="<c:out value='${vf.name}' />">
              <div class="invalid-feedback"><c:out value="${empty venueErrors.name ? 'Venue name is required.' : venueErrors.name}" /></div>
            </div>
            <div class="col-md-8">
              <label for="vmLoc" class="form-label">Location<span class="req" aria-hidden="true">*</span></label>
              <input type="text" class="form-control${not empty venueErrors.location ? ' is-invalid' : ''}" id="vmLoc" name="location" required maxlength="150" value="<c:out value='${vf.location}' />">
              <div class="invalid-feedback"><c:out value="${empty venueErrors.location ? 'Location is required.' : venueErrors.location}" /></div>
            </div>
            <div class="col-md-4">
              <label for="vmCap" class="form-label">Capacity<span class="req" aria-hidden="true">*</span></label>
              <input type="number" class="form-control${not empty venueErrors.capacity ? ' is-invalid' : ''}" id="vmCap" name="capacity" required min="1" max="5000" step="1" value="<c:out value='${vf.capacity}' />">
              <div class="invalid-feedback"><c:out value="${empty venueErrors.capacity ? 'Capacity must be greater than 0.' : venueErrors.capacity}" /></div>
            </div>
            <div class="col-12">
              <label for="vmFac" class="form-label">Facilities</label>
              <input type="text" class="form-control${not empty venueErrors.facilities ? ' is-invalid' : ''}" id="vmFac" name="facilities" maxlength="255" aria-describedby="vmFacHelp" value="<c:out value='${vf.facilities}' />">
              <div class="invalid-feedback"><c:out value="${venueErrors.facilities}" /></div>
              <div id="vmFacHelp" class="form-text">Separate with commas, e.g. Projector, PA system, Wi-Fi.</div>
            </div>
            <div class="col-12">
              <label for="vmDesc" class="form-label">Description</label>
              <textarea class="form-control" id="vmDesc" name="description" rows="2" maxlength="500"><c:out value="${vf.description}" /></textarea>
            </div>
            <div class="col-12">
              <div class="form-check form-switch">
                <input class="form-check-input" type="checkbox" role="switch" id="vmActive" name="active" value="1" ${empty vf or vf.active ? 'checked' : ''}>
                <label class="form-check-label" for="vmActive">Active (bookable and visible in search)</label>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary"><i class="bi bi-save me-1" aria-hidden="true"></i>Save venue</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%-- ===== Deactivate confirm (soft delete) ===== --%>
<div class="modal fade" id="deactivateModal" tabindex="-1" aria-labelledby="dmTitle" aria-hidden="true" data-fillable>
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <form action="${ctx}/admin/venues" method="post">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="deactivate">
        <input type="hidden" name="venueId" value="">
        <div class="modal-header">
          <h2 class="modal-title fs-5" id="dmTitle"><i class="bi bi-pause-circle text-warning me-2" aria-hidden="true"></i>Deactivate <span data-text="vname"></span>?</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <p class="mb-2"><span class="venue-code" data-text="vcode"></span> will be hidden from venue search and cannot be booked.</p>
          <ul class="small text-muted-2 mb-3">
            <li>Existing reservations are kept and still appear in reports.</li>
            <li>You can reactivate the venue at any time.</li>
          </ul>
          <div class="alert alert-warning small d-flex gap-2 mb-0"><i class="bi bi-exclamation-triangle" aria-hidden="true"></i>
            <div>Upcoming pending requests for this venue: <strong data-text="vpending"></strong>. They cannot be approved while the venue is inactive; review them in Requests.</div></div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Keep active</button>
          <button type="submit" class="btn btn-warning"><i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Yes, deactivate</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%-- ===== Add / Edit blocked period ===== --%>
<c:set var="bf" value="${blockedForm}" />
<div class="modal fade" id="blockedModal" tabindex="-1" aria-labelledby="bmTitle" aria-hidden="true" data-fillable ${openModal == 'blockedModal' ? 'data-open-on-load' : ''}>
  <div class="modal-dialog modal-lg modal-dialog-centered">
    <div class="modal-content">
      <form class="needs-validation" novalidate action="${ctx}/admin/venues" method="post">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="saveBlocked">
        <input type="hidden" name="blockedId" value="<c:out value='${bf.blockedId}' />">
        <div class="modal-header">
          <h2 class="modal-title fs-5 js-title" id="bmTitle"><c:out value="${bf.edit ? 'Edit blocked period' : 'Add blocked period'}" /></h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <c:if test="${not empty blockedAlert}">
            <div class="alert alert-danger small d-flex gap-2 js-server-alert" role="alert"><i class="bi bi-calendar-x" aria-hidden="true"></i><div><c:out value="${blockedAlert}" /></div></div>
          </c:if>
          <div class="mb-3">
            <label for="bmVenue" class="form-label">Venue<span class="req" aria-hidden="true">*</span></label>
            <select id="bmVenue" name="venueId" class="form-select${not empty blockedErrors.venueId ? ' is-invalid' : ''}" required>
              <option value="">Choose a venue&hellip;</option>
              <c:forEach items="${allVenues}" var="v">
                <option value="${v.id}" ${bf.venueId == v.id ? 'selected' : ''}><c:out value="${v.code}" /> &middot; <c:out value="${v.name}" /><c:if test="${not v.active}"> (inactive)</c:if></option>
              </c:forEach>
            </select>
            <div class="invalid-feedback"><c:out value="${empty blockedErrors.venueId ? 'Choose a venue.' : blockedErrors.venueId}" /></div>
          </div>
          <div class="row g-3 mb-3">
            <div class="col-sm-6">
              <label for="bmFrom" class="form-label">From<span class="req" aria-hidden="true">*</span></label>
              <input type="datetime-local" id="bmFrom" name="start" class="form-control${not empty blockedErrors.start ? ' is-invalid' : ''}" required step="1800" value="<c:out value='${bf.start}' />">
              <div class="invalid-feedback"><c:out value="${empty blockedErrors.start ? 'Choose a start date and time.' : blockedErrors.start}" /></div>
            </div>
            <div class="col-sm-6">
              <label for="bmTo" class="form-label">To<span class="req" aria-hidden="true">*</span></label>
              <input type="datetime-local" id="bmTo" name="end" class="form-control${not empty blockedErrors.end ? ' is-invalid' : ''}" required step="1800" min="${minDateTime}" data-after="bmFrom" value="<c:out value='${bf.end}' />">
              <div class="invalid-feedback"><c:out value="${empty blockedErrors.end ? 'End must be after the start.' : blockedErrors.end}" /></div>
            </div>
          </div>
          <label for="bmReason" class="form-label">Reason<span class="req" aria-hidden="true">*</span></label>
          <input type="text" id="bmReason" name="reason" class="form-control${not empty blockedErrors.reason ? ' is-invalid' : ''}" required maxlength="255" placeholder="e.g. Faculty examination" value="<c:out value='${bf.reason}' />">
          <div class="invalid-feedback"><c:out value="${empty blockedErrors.reason ? 'Reason is required.' : blockedErrors.reason}" /></div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary"><i class="bi bi-save me-1" aria-hidden="true"></i>Save blocked period</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%-- ===== Delete blocked period ===== --%>
<div class="modal fade" id="deleteModal" tabindex="-1" aria-labelledby="xmTitle" aria-hidden="true" data-fillable>
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <form action="${ctx}/admin/venues" method="post">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="deleteBlocked">
        <input type="hidden" name="blockedId" value="">
        <div class="modal-header">
          <h2 class="modal-title fs-5" id="xmTitle"><i class="bi bi-trash3 text-danger me-2" aria-hidden="true"></i>Delete blocked period <span data-text="bid"></span>?</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <div class="p-3 rounded-3 bg-light border small mb-3">
            <div class="fw-semibold" data-text="breason"></div>
            <div class="text-muted-2" data-text="bwhen"></div>
          </div>
          <p class="small text-danger mb-0"><i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i>This cannot be undone. The time becomes bookable again.</p>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-danger"><i class="bi bi-trash3 me-1" aria-hidden="true"></i>Yes, delete</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
