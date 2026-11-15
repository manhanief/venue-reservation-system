<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.1 Login (Flow 1, steps 1.3–1.13). Request attributes: email, errors (map), alert, notice. --%>
<c:set var="pageTitle" value="Log in" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/jspf/navbar_public.jspf" %>

<main class="d-flex align-items-center py-4 py-md-5">
  <div class="container auth-wrap">
    <div class="vrs-card auth-card">
      <div class="row g-0">
        <div class="col-lg-5 auth-side d-none d-lg-block">
          <p class="small-caps text-white-50 mb-2">Campus venue booking</p>
          <h2>Book lecture halls, seminar rooms and labs in one place.</h2>
          <div class="feature">
            <i class="bi bi-search" aria-hidden="true"></i>
            <div><strong>Find a venue</strong><p>Search active venues by keyword, capacity and date.</p></div>
          </div>
          <div class="feature">
            <i class="bi bi-calendar2-check" aria-hidden="true"></i>
            <div><strong>Check availability first</strong><p>See approved bookings and blocked periods before you request.</p></div>
          </div>
          <div class="feature">
            <i class="bi bi-bell" aria-hidden="true"></i>
            <div><strong>Track every request</strong><p>Follow Pending, Approved, Rejected and Cancelled status with admin remarks.</p></div>
          </div>
        </div>

        <div class="col-lg-7 auth-form">
          <h1 class="h3 fw-bold mb-1">Log in</h1>
          <p class="text-muted-2 mb-4">One login for applicants and administrators. The system opens the right home page for your role.</p>

          <c:choose>
            <c:when test="${alert == 'invalid'}">
              <div class="alert alert-danger d-flex gap-2 align-items-start" role="alert">
                <i class="bi bi-exclamation-octagon-fill mt-1" aria-hidden="true"></i>
                <div><strong>Invalid email or password.</strong> Please check your details and try again.</div>
              </div>
            </c:when>
            <c:when test="${alert == 'inactive'}">
              <div class="alert alert-warning d-flex gap-2 align-items-start" role="alert">
                <i class="bi bi-person-lock mt-1" aria-hidden="true"></i>
                <div><strong>This account is inactive.</strong> Inactive accounts cannot log in. Please contact the VRS administrator.</div>
              </div>
            </c:when>
            <c:when test="${alert == 'dberror'}">
              <div class="alert alert-danger d-flex gap-2 align-items-start" role="alert">
                <i class="bi bi-database-exclamation mt-1" aria-hidden="true"></i>
                <div><strong>We could not log you in right now.</strong> Please try again in a moment.</div>
              </div>
            </c:when>
            <c:when test="${notice == 'expired'}">
              <div class="alert alert-info d-flex gap-2 align-items-start" role="status">
                <i class="bi bi-clock-history mt-1" aria-hidden="true"></i>
                <div><strong>Your session has expired</strong> after 15 minutes of inactivity. Please log in again.</div>
              </div>
            </c:when>
            <c:when test="${notice == 'changed'}">
              <div class="alert alert-warning d-flex gap-2 align-items-start" role="status">
                <i class="bi bi-person-exclamation mt-1" aria-hidden="true"></i>
                <div><strong>Your account was changed by an administrator.</strong> Please log in again. Inactive accounts cannot log in.</div>
              </div>
            </c:when>
            <c:when test="${notice == 'loggedout'}">
              <div class="alert alert-success d-flex gap-2 align-items-start" role="status">
                <i class="bi bi-check-circle-fill mt-1" aria-hidden="true"></i>
                <div>You have logged out successfully.</div>
              </div>
            </c:when>
          </c:choose>

          <form class="needs-validation" novalidate action="${ctx}/login" method="post" autocomplete="on">
            <%@ include file="/WEB-INF/jspf/csrf.jspf" %>

            <div class="mb-3">
              <label for="email" class="form-label">Email address<span class="req" aria-hidden="true">*</span></label>
              <div class="input-group has-validation">
                <span class="input-group-text"><i class="bi bi-envelope" aria-hidden="true"></i></span>
                <input type="email" class="form-control${not empty errors.email ? ' is-invalid' : ''}" id="email" name="email"
                       required maxlength="120" pattern="^[^\s@]+@[^\s@]+\.[^\s@]{2,}$" autocomplete="username"
                       placeholder="name@student.example.edu.my" aria-describedby="emailFeedback"
                       value="<c:out value='${email}' />">
                <div id="emailFeedback" class="invalid-feedback">
                  <c:out value="${empty errors.email ? 'Enter a valid email address, e.g. name@student.example.edu.my.' : errors.email}" />
                </div>
              </div>
            </div>

            <div class="mb-3">
              <label for="password" class="form-label">Password<span class="req" aria-hidden="true">*</span></label>
              <div class="input-group has-validation">
                <span class="input-group-text"><i class="bi bi-lock" aria-hidden="true"></i></span>
                <input type="password" class="form-control${not empty errors.password ? ' is-invalid' : ''}" id="password" name="password"
                       required maxlength="72" autocomplete="current-password" aria-describedby="passwordFeedback"
                       ${not empty email ? 'autofocus' : ''}>
                <button class="btn btn-outline-secondary" type="button" data-toggle-password="password" aria-label="Show password">
                  <i class="bi bi-eye" aria-hidden="true"></i>
                </button>
                <div id="passwordFeedback" class="invalid-feedback">Password is required.</div>
              </div>
            </div>

            <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
              <i class="bi bi-box-arrow-in-right me-1" aria-hidden="true"></i>Log in
            </button>
          </form>

          <div class="d-flex gap-2 mt-4 p-3 rounded-3 bg-light border small text-muted-2">
            <i class="bi bi-info-circle text-primary" aria-hidden="true"></i>
            <div>
              <strong class="text-body">Inactive accounts cannot log in.</strong>
              If your account has been deactivated, contact the VRS administrator.
              For your security, you are logged out after 15 minutes of inactivity.
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
