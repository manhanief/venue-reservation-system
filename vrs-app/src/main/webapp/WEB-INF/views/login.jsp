<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.1 Login (Flow 1, steps 1.3–1.13). Request attributes: email, errors (map), alert, notice. --%>
<c:set var="pageTitle" value="Log in" />
<!doctype html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="auth-page">
<%@ include file="/WEB-INF/jspf/navbar_public.jspf" %>

<main class="d-flex align-items-center py-4 py-md-5">
  <div class="container auth-wrap">
    <div class="vrs-card auth-card">
      <div class="row g-0">
        <div class="col-lg-5 auth-side d-none d-lg-block">
          <p class="small-caps text-white-50 mb-2">Venue Reservation System</p>
          <h2>Welcome back</h2>
          <div class="feature">
            <i class="bi bi-search" aria-hidden="true"></i>
            <div><strong>Find a venue</strong></div>
          </div>
          <div class="feature">
            <i class="bi bi-calendar2-check" aria-hidden="true"></i>
            <div><strong>Check availability first</strong></div>
          </div>
          <div class="feature">
            <i class="bi bi-bell" aria-hidden="true"></i>
            <div><strong>Track every booking</strong></div>
          </div>
        </div>

        <div class="col-lg-7 auth-form">
          <h1 class="h3 fw-bold mb-1">Login</h1>
          <p class="text-muted-2 mb-4">Enter your email and password to log in.</p>

          <c:choose>
            <c:when test="${alert == 'invalid'}">
              <div class="alert alert-danger d-flex gap-2 align-items-start" role="alert">
                <i class="bi bi-exclamation-octagon-fill mt-1" aria-hidden="true"></i>
                <div><strong>Email or password is not right.</strong> Please check both and try again.</div>
              </div>
            </c:when>
            <c:when test="${alert == 'inactive'}">
              <div class="alert alert-warning d-flex gap-2 align-items-start" role="alert">
                <i class="bi bi-person-lock mt-1" aria-hidden="true"></i>
                <div><strong>Your account is inactive.</strong> Please ask the VRS administrator to reactivate it.</div>
              </div>
            </c:when>
            <c:when test="${alert == 'dberror'}">
              <div class="alert alert-danger d-flex gap-2 align-items-start" role="alert">
                <i class="bi bi-database-exclamation mt-1" aria-hidden="true"></i>
                <div><strong>Sorry, we cannot log you in right now.</strong> Please try again in a moment.</div>
              </div>
            </c:when>
            <c:when test="${notice == 'expired'}">
              <div class="alert alert-info d-flex gap-2 align-items-start" role="status">
                <i class="bi bi-clock-history mt-1" aria-hidden="true"></i>
                <div><strong>Your session ended</strong> after 15 minutes without activity, to keep your account safe. Please log in again.</div>
              </div>
            </c:when>
            <c:when test="${notice == 'changed'}">
              <div class="alert alert-warning d-flex gap-2 align-items-start" role="status">
                <i class="bi bi-person-exclamation mt-1" aria-hidden="true"></i>
                <div><strong>An administrator updated your account.</strong> Please log in again to continue.</div>
              </div>
            </c:when>
            <c:when test="${notice == 'loggedout'}">
              <div class="alert alert-success d-flex gap-2 align-items-start" role="status">
                <i class="bi bi-check-circle-fill mt-1" aria-hidden="true"></i>
                <div><strong>You are logged out.</strong> See you next time!</div>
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

            <button type="submit" class="btn btn-primary btn-lg w-100 mt-2">
              <i class="bi bi-box-arrow-in-right me-1" aria-hidden="true"></i>Log in
            </button>
          </form>

        </div>
      </div>
    </div>
  </div>
</main>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
