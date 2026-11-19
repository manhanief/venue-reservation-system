<%@ include file="/WEB-INF/jspf/init.jspf" %>
<%-- 5.7 Users: account management by administrators (Flow 3e). There is no self-registration.
     Attributes: users, allCount, q, role, sort, dir, keepParams, navPending; after a failed save:
     userForm/userErrors/userAlert or resetUser/resetError, and openModal. --%>
<c:set var="pageTitle" value="Users" />
<c:set var="activeNav" value="users" />
<c:set var="listPath" value="/admin/users" />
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
          <li class="breadcrumb-item active" aria-current="page">Users</li>
        </ol>
      </nav>
      <h1>Users</h1>
      <p class="lead-sm">Only administrators create accounts. Add applicants and administrators, change roles, reset passwords and deactivate accounts.</p>
    </div>
    <button type="button" class="btn btn-primary btn-sm" data-bs-toggle="modal" data-bs-target="#userModal" data-title="Add user"
            data-fill='{"userId":"","fullName":"","email":"","phone":"","role":"Applicant","active":"true","password":"","confirmPassword":""}'>
      <i class="bi bi-person-plus me-1" aria-hidden="true"></i>Add user</button>
  </div>
</header>

<main class="py-4">
  <div class="container">
    <form class="d-flex flex-wrap gap-2 mb-3" action="${ctx}/admin/users" method="get" role="search">
      <div class="input-group" style="max-width: 340px;">
        <span class="input-group-text bg-white"><i class="bi bi-search" aria-hidden="true"></i></span>
        <input type="search" class="form-control" name="q" maxlength="60" placeholder="Search name or email" aria-label="Search name or email" value="<c:out value='${q}' />">
      </div>
      <select name="role" class="form-select" style="max-width: 200px;" aria-label="Filter by role">
        <option value="">All roles</option>
        <option ${role == 'Applicant' ? 'selected' : ''}>Applicant</option>
        <option ${role == 'Administrator' ? 'selected' : ''}>Administrator</option>
      </select>
      <button class="btn btn-outline-primary" type="submit"><i class="bi bi-funnel me-1" aria-hidden="true"></i>Filter</button>
      <c:if test="${not empty q or not empty role}"><a class="btn btn-light border" href="${ctx}/admin/users">Clear</a></c:if>
    </form>

    <section class="vrs-card" aria-label="Users">
      <div class="table-responsive">
        <table class="table vrs-table table-stack table-hover">
          <thead>
            <tr>
              <c:set var="colCss" value="" />
              <c:set var="col" value="name" /><c:set var="colLabel" value="Name" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
              <c:set var="col" value="email" /><c:set var="colLabel" value="Email" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
              <th scope="col">Phone</th>
              <c:set var="col" value="role" /><c:set var="colLabel" value="Role" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
              <c:set var="col" value="status" /><c:set var="colLabel" value="Status" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
              <c:set var="col" value="created" /><c:set var="colLabel" value="Created" /><%@ include file="/WEB-INF/jspf/sort_th.jspf" %>
              <th scope="col" class="text-end">Actions</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${users}" var="u">
              <c:set var="isMe" value="${u.id == sessionScope.authUser.id}" />
              <tr class="${u.active ? '' : 'row-inactive'}">
                <td data-label="Name" class="fw-semibold text-body col-name"><c:out value="${u.fullName}" /><c:if test="${isMe}"> <span class="badge text-bg-light border ms-1">You</span></c:if></td>
                <td data-label="Email"><c:out value="${u.email}" /></td>
                <td data-label="Phone" class="when"><c:out value="${empty u.phone ? '—' : u.phone}" /></td>
                <td data-label="Role">
                  <c:choose>
                    <c:when test="${u.admin}"><span class="active-badge text-bg-primary"><i class="bi bi-shield-lock me-1" aria-hidden="true"></i>Administrator</span></c:when>
                    <c:otherwise><span class="active-badge text-bg-light border"><i class="bi bi-person me-1" aria-hidden="true"></i>Applicant</span></c:otherwise>
                  </c:choose>
                </td>
                <td data-label="Status">
                  <c:choose>
                    <c:when test="${u.active}"><span class="active-badge text-bg-success"><i class="bi bi-check-circle me-1" aria-hidden="true"></i>Active</span></c:when>
                    <c:otherwise><span class="active-badge text-bg-secondary"><i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Inactive</span></c:otherwise>
                  </c:choose>
                </td>
                <td data-label="Created" class="when small"><c:out value="${u.createdLabel}" /></td>
                <td data-label="Actions" class="text-end text-nowrap">
                  <button type="button" class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#userModal"
                          data-title="Edit user" data-fill="<c:out value='${u.editJson}' />"><i class="bi bi-pencil me-1" aria-hidden="true"></i>Edit</button>
                  <button type="button" class="btn btn-sm btn-outline-secondary" data-bs-toggle="modal" data-bs-target="#passwordModal"
                          data-fill="<c:out value='${u.actionJson}' />"><i class="bi bi-key me-1" aria-hidden="true"></i>Reset password</button>
                  <c:choose>
                    <c:when test="${isMe}"><button type="button" class="btn btn-sm btn-outline-warning" disabled title="You cannot deactivate your own account"><i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Deactivate</button></c:when>
                    <c:when test="${u.active}">
                      <button type="button" class="btn btn-sm btn-outline-warning" data-bs-toggle="modal" data-bs-target="#deactivateUserModal"
                              data-fill="<c:out value='${u.actionJson}' />"><i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Deactivate</button>
                    </c:when>
                    <c:otherwise>
                      <form method="post" action="${ctx}/admin/users" class="d-inline">
                        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
                        <input type="hidden" name="action" value="reactivate"><input type="hidden" name="userId" value="${u.id}">
                        <button type="submit" class="btn btn-sm btn-outline-success"><i class="bi bi-play-circle me-1" aria-hidden="true"></i>Reactivate</button>
                      </form>
                    </c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty users}"><tr><td colspan="7" class="text-center text-muted-2 py-4">No account matches these filters.</td></tr></c:if>
          </tbody>
        </table>
      </div>
      <div class="table-foot"><span>Showing <c:out value="${fn:length(users)}" /> of <c:out value="${allCount}" /> accounts</span></div>
    </section>
    <p class="small text-muted-2 mt-3"><i class="bi bi-info-circle me-1" aria-hidden="true"></i>
      Accounts are never deleted. A deactivated user cannot log in, and is logged out at their next click. You cannot remove your own administrator role or deactivate yourself.</p>
  </div>
</main>

<%-- ===== Add / Edit user ===== --%>
<c:set var="uf" value="${userForm}" />
<div class="modal fade" id="userModal" tabindex="-1" aria-labelledby="umTitle" aria-hidden="true" data-fillable ${openModal == 'userModal' ? 'data-open-on-load' : ''}>
  <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
    <div class="modal-content">
      <form class="needs-validation" novalidate action="${ctx}/admin/users" method="post" autocomplete="off">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="saveUser">
        <input type="hidden" name="userId" value="<c:out value='${uf.userId}' />">
        <div class="modal-header">
          <h2 class="modal-title fs-5 js-title" id="umTitle"><c:out value="${uf.edit ? 'Edit user' : 'Add user'}" /></h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <c:if test="${not empty userAlert}">
            <div class="alert alert-danger small d-flex gap-2 js-server-alert" role="alert"><i class="bi bi-exclamation-octagon-fill" aria-hidden="true"></i><div><c:out value="${userAlert}" /></div></div>
          </c:if>
          <div class="row g-3">
            <div class="col-md-6">
              <label for="umName" class="form-label">Full name<span class="req" aria-hidden="true">*</span></label>
              <input type="text" class="form-control${not empty userErrors.fullName ? ' is-invalid' : ''}" id="umName" name="fullName" required minlength="3" maxlength="100" value="<c:out value='${uf.fullName}' />">
              <div class="invalid-feedback"><c:out value="${empty userErrors.fullName ? 'Full name is required (3 to 100 characters).' : userErrors.fullName}" /></div>
            </div>
            <div class="col-md-6">
              <label for="umEmail" class="form-label">Email<span class="req" aria-hidden="true">*</span></label>
              <input type="email" class="form-control${not empty userErrors.email ? ' is-invalid' : ''}" id="umEmail" name="email" required maxlength="120"
                     pattern="^[^\s@]+@[^\s@]+\.[^\s@]{2,}$" placeholder="name@student.example.edu.my" value="<c:out value='${uf.email}' />">
              <div class="invalid-feedback"><c:out value="${empty userErrors.email ? 'Enter a valid email address.' : userErrors.email}" /></div>
              <div class="form-text">Used to log in. Must be unique.</div>
            </div>
            <div class="col-md-6">
              <label for="umPhone" class="form-label">Phone <span class="text-muted-2 fw-normal">(optional)</span></label>
              <input type="tel" class="form-control${not empty userErrors.phone ? ' is-invalid' : ''}" id="umPhone" name="phone" maxlength="20" pattern="^[0-9+\- ]{7,20}$" placeholder="013-000 2008" value="<c:out value='${uf.phone}' />">
              <div class="invalid-feedback"><c:out value="${empty userErrors.phone ? 'Use 7 to 20 digits, spaces, + or -.' : userErrors.phone}" /></div>
            </div>
            <div class="col-md-6">
              <label for="umRole" class="form-label">Role<span class="req" aria-hidden="true">*</span></label>
              <select id="umRole" name="role" class="form-select${not empty userErrors.role ? ' is-invalid' : ''}" required>
                <option value="Applicant" ${empty uf or uf.role == 'Applicant' ? 'selected' : ''}>Applicant (student or staff)</option>
                <option value="Administrator" ${uf.role == 'Administrator' ? 'selected' : ''}>Administrator</option>
              </select>
              <div class="invalid-feedback"><c:out value="${userErrors.role}" /></div>
            </div>
            <%-- First password: only when adding (the edit pre-fill clears these and the server ignores them on edit) --%>
            <div class="col-md-6 js-new-only${uf.edit ? ' d-none' : ''}">
              <label for="umPw" class="form-label">First password<span class="req" aria-hidden="true">*</span></label>
              <div class="input-group has-validation">
                <input type="password" class="form-control${not empty userErrors.password ? ' is-invalid' : ''}" id="umPw" name="password" maxlength="72" ${uf.edit ? '' : 'required'}
                       pattern="^(?=.*[A-Za-z])(?=.*\d).{8,72}$" autocomplete="new-password" aria-describedby="umPwHelp">
                <button class="btn btn-outline-secondary" type="button" data-toggle-password="umPw" aria-label="Show password"><i class="bi bi-eye" aria-hidden="true"></i></button>
                <div class="invalid-feedback"><c:out value="${empty userErrors.password ? 'Use 8 to 72 characters with at least one letter and one number.' : userErrors.password}" /></div>
              </div>
              <div id="umPwHelp" class="form-text">At least 8 characters, with a letter and a number.</div>
            </div>
            <div class="col-md-6 js-new-only${uf.edit ? ' d-none' : ''}">
              <label for="umPw2" class="form-label">Confirm password<span class="req" aria-hidden="true">*</span></label>
              <input type="password" class="form-control" id="umPw2" name="confirmPassword" maxlength="72" ${uf.edit ? '' : 'required'} autocomplete="new-password" data-same-as="umPw">
              <div class="invalid-feedback">The two passwords do not match.</div>
            </div>
            <div class="col-12">
              <div class="form-check form-switch">
                <input class="form-check-input${not empty userErrors.active ? ' is-invalid' : ''}" type="checkbox" role="switch" id="umActive" name="active" value="1" ${empty uf or uf.active ? 'checked' : ''}>
                <label class="form-check-label" for="umActive">Active (can log in)</label>
                <div class="invalid-feedback"><c:out value="${userErrors.active}" /></div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary"><i class="bi bi-save me-1" aria-hidden="true"></i>Save user</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%-- ===== Reset password ===== --%>
<div class="modal fade" id="passwordModal" tabindex="-1" aria-labelledby="pmTitle" aria-hidden="true" data-fillable ${openModal == 'passwordModal' ? 'data-open-on-load' : ''}>
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <form class="needs-validation" novalidate action="${ctx}/admin/users" method="post" autocomplete="off">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="resetPassword">
        <input type="hidden" name="userId" value="${resetUser.id}">
        <div class="modal-header">
          <h2 class="modal-title fs-5" id="pmTitle"><i class="bi bi-key text-primary me-2" aria-hidden="true"></i>Reset password</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <div class="p-3 rounded-3 bg-light border small mb-3">
            <div class="fw-semibold" data-text="uname"><c:out value="${resetUser.fullName}" /></div>
            <div class="text-muted-2" data-text="uemail"><c:out value="${resetUser.email}" /></div>
          </div>
          <label for="pmPw" class="form-label">New password<span class="req" aria-hidden="true">*</span></label>
          <div class="input-group has-validation mb-3">
            <input type="password" class="form-control${not empty resetError ? ' is-invalid' : ''}" id="pmPw" name="password" required maxlength="72"
                   pattern="^(?=.*[A-Za-z])(?=.*\d).{8,72}$" autocomplete="new-password">
            <button class="btn btn-outline-secondary" type="button" data-toggle-password="pmPw" aria-label="Show password"><i class="bi bi-eye" aria-hidden="true"></i></button>
            <div class="invalid-feedback"><c:out value="${empty resetError ? 'Use 8 to 72 characters with at least one letter and one number.' : resetError}" /></div>
          </div>
          <label for="pmPw2" class="form-label">Confirm new password<span class="req" aria-hidden="true">*</span></label>
          <input type="password" class="form-control" id="pmPw2" name="confirmPassword" required maxlength="72" autocomplete="new-password" data-same-as="pmPw">
          <div class="invalid-feedback">The two passwords do not match.</div>
          <p class="small text-muted-2 mt-3 mb-0"><i class="bi bi-info-circle me-1" aria-hidden="true"></i>The password is stored as a BCrypt hash. Give it to the user securely.</p>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary"><i class="bi bi-key me-1" aria-hidden="true"></i>Set new password</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%-- ===== Deactivate confirm ===== --%>
<div class="modal fade" id="deactivateUserModal" tabindex="-1" aria-labelledby="duTitle" aria-hidden="true" data-fillable>
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <form action="${ctx}/admin/users" method="post">
        <%@ include file="/WEB-INF/jspf/csrf.jspf" %>
        <input type="hidden" name="action" value="deactivate">
        <input type="hidden" name="userId" value="">
        <div class="modal-header">
          <h2 class="modal-title fs-5" id="duTitle"><i class="bi bi-pause-circle text-warning me-2" aria-hidden="true"></i>Deactivate <span data-text="uname"></span>?</h2>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body">
          <p class="mb-2"><span data-text="uemail"></span> will not be able to log in. If they are logged in now, they are logged out at their next click.</p>
          <ul class="small text-muted-2 mb-0">
            <li>Their reservations and decisions are kept and still appear in reports.</li>
            <li>You can reactivate the account at any time.</li>
          </ul>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-light border" data-bs-dismiss="modal">Keep active</button>
          <button type="submit" class="btn btn-warning"><i class="bi bi-pause-circle me-1" aria-hidden="true"></i>Yes, deactivate</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
