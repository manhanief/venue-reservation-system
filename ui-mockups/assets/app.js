/* =====================================================================
   VRS mockups: demo interactions only (no data, no server calls).
   In the real system these behaviours come from JSP + Servlets; the
   client-side validation part (HTML5 + regex) is kept as-is.

   Mockup states: open any page with ?state=<name> to show that state.
     <body data-states="default=Default|client=Inline errors">  -> switcher menu
     data-show-state="a b"      element visible only in states a or b
     data-hide-state="a"        element hidden in state a
     data-invalid-state="a"     form control gets .is-invalid in state a
     data-state-value="a:text"  control gets this value in state a
     data-modal-state="a"       modal opens on load in state a
     data-toast-state="a"       element's HTML is shown as a toast in state a
   Add ?shot=1 to hide the switcher (used for screenshots).
   ===================================================================== */
(function () {
  "use strict";

  const params = new URLSearchParams(window.location.search);
  const state = params.get("state") || "default";
  const inState = (list) => (list || "").split(/\s+/).includes(state);

  if (params.get("shot") === "1") document.documentElement.classList.add("is-shot");

  /* ---------- Toasts -------------------------------------------------- */
  // Same pop-up design as the real app (vrs-app/.../assets/app.js); here the demo text may contain
  // <strong>title</strong><br>detail. Errors stay longer; hover or focus pauses the timer.
  const TOAST_STYLE = {
    success: { icon: "bi-check-circle-fill", ms: 5000 },
    info: { icon: "bi-info-circle-fill", ms: 5000 },
    warning: { icon: "bi-exclamation-triangle-fill", ms: 7000 },
    danger: { icon: "bi-exclamation-octagon-fill", ms: 8000 },
  };

  function toast(html, type) {
    const kind = TOAST_STYLE[type] ? type : "success";
    const style = TOAST_STYLE[kind];
    let box = document.querySelector(".toast-container");
    if (!box) {
      box = document.createElement("div");
      box.className = "toast-container position-fixed top-0 end-0 p-3";
      document.body.appendChild(box);
    }
    const el = document.createElement("div");
    el.className = `toast vrs-toast vrs-toast-${kind}`;
    el.setAttribute("role", kind === "danger" ? "alert" : "status");
    el.setAttribute("aria-live", kind === "danger" ? "assertive" : "polite");
    el.setAttribute("aria-atomic", "true");
    el.style.setProperty("--toast-ms", `${style.ms}ms`);
    el.innerHTML =
      `<div class="toast-body"><span class="toast-icon"><i class="bi ${style.icon}" aria-hidden="true"></i></span>` +
      `<div class="toast-text">${html.replace("<br>", "")}</div>` +
      `<button type="button" class="btn-close" data-bs-dismiss="toast" aria-label="Close message"></button></div>` +
      `<div class="toast-progress" aria-hidden="true"><span></span></div>`;
    box.appendChild(el);
    const t = new bootstrap.Toast(el, { autohide: false });
    el.querySelector(".toast-progress span").addEventListener("animationend", () => t.hide());
    el.addEventListener("hidden.bs.toast", () => el.remove());
    t.show();
  }

  /* ---------- Apply the mockup state ---------------------------------- */
  function applyState() {
    document.querySelectorAll("[data-show-state]").forEach((el) => {
      el.classList.toggle("d-none", !inState(el.dataset.showState));
    });
    document.querySelectorAll("[data-hide-state]").forEach((el) => {
      if (inState(el.dataset.hideState)) el.classList.add("d-none");
    });
    document.querySelectorAll("[data-invalid-state]").forEach((el) => {
      el.classList.toggle("is-invalid", inState(el.dataset.invalidState));
    });
    document.querySelectorAll("[data-state-value]").forEach((el) => {
      el.dataset.stateValue.split("|").forEach((pair) => {
        const i = pair.indexOf(":");
        if (pair.slice(0, i) === state) el.value = pair.slice(i + 1);
      });
    });
    document.querySelectorAll("[data-modal-state]").forEach((el) => {
      if (inState(el.dataset.modalState)) bootstrap.Modal.getOrCreateInstance(el).show();
    });
    document.querySelectorAll("[data-toast-state]").forEach((el) => {
      if (inState(el.dataset.toastState)) toast(el.innerHTML, el.dataset.toastType);
    });
  }

  function buildSwitcher() {
    const spec = document.body.dataset.states;
    if (!spec) return;
    const items = spec.split("|").map((s) => s.split("="));
    const wrap = document.createElement("div");
    wrap.className = "mockup-switcher dropup no-print";
    const current = (items.find(([k]) => k === state) || items[0])[1];
    wrap.innerHTML =
      `<button class="btn btn-dark btn-sm dropdown-toggle" type="button" data-bs-toggle="dropdown" ` +
      `aria-expanded="false"><i class="bi bi-layers me-1" aria-hidden="true"></i>Mockup state: ${current}</button>` +
      `<ul class="dropdown-menu">` +
      `<li><h6 class="dropdown-header">Show this screen as&hellip;</h6></li>` +
      items.map(([k, label]) => {
        const url = new URL(window.location.href);
        k === "default" ? url.searchParams.delete("state") : url.searchParams.set("state", k);
        return `<li><a class="dropdown-item${k === state ? " active" : ""}" href="${url.search || "?"}">${label}</a></li>`;
      }).join("") + `</ul>`;
    document.body.appendChild(wrap);
  }

  /* ---------- Client-side validation (HTML5 + regex) ------------------ */
  /** Number of letters; spaces, digits and symbols do not count. */
  function letterCount(text) {
    return ((text || "").match(/\p{L}/gu) || []).length;
  }

  function wireForms() {
    document.querySelectorAll("form.needs-validation").forEach((form) => {
      form.addEventListener("submit", (ev) => {
        ev.preventDefault();
        form.querySelectorAll("[data-server-error]").forEach((el) => el.classList.add("d-none"));
        form.querySelectorAll(".is-invalid").forEach((el) => el.classList.remove("is-invalid"));
        // custom rules: data-min-date="YYYY-MM-DD"
        form.querySelectorAll("[data-min-date]").forEach((el) => {
          el.setCustomValidity(el.value && el.value < el.dataset.minDate ? "past" : "");
        });
        // data-min-letters="3": a text needs at least this many letters (e.g. Purpose)
        form.querySelectorAll("[data-min-letters]").forEach((el) => {
          el.setCustomValidity(el.value.trim() && letterCount(el.value) < Number(el.dataset.minLetters) ? "letters" : "");
        });
        const ok = form.checkValidity();
        form.classList.add("was-validated");
        if (!ok) {
          const first = form.querySelector(":invalid");
          if (first) first.focus();
          return;
        }
        const handler = form.dataset.demoSubmit && VRS.handlers[form.dataset.demoSubmit];
        if (handler) return handler(form);
        const modal = form.closest(".modal");
        if (modal) bootstrap.Modal.getOrCreateInstance(modal).hide();
        if (form.dataset.successToast) toast(form.dataset.successToast, "success");
        if (form.dataset.next) window.location.href = form.dataset.next;
      });
    });
  }

  /* ---------- Sortable table headers ---------------------------------- */
  function wireSort() {
    document.querySelectorAll("th.sortable").forEach((th) => {
      th.setAttribute("tabindex", "0");
      const run = () => {
        const table = th.closest("table");
        const idx = Array.from(th.parentNode.children).indexOf(th);
        const dir = th.getAttribute("aria-sort") === "ascending" ? "descending" : "ascending";
        table.querySelectorAll("th.sortable").forEach((h) => {
          h.removeAttribute("aria-sort");
          const ic = h.querySelector(".sort-icon");
          if (ic) ic.className = "bi bi-arrow-down-up sort-icon";
        });
        th.setAttribute("aria-sort", dir);
        th.querySelector(".sort-icon").className =
          `bi ${dir === "ascending" ? "bi-sort-up" : "bi-sort-down"} sort-icon`;
        const body = table.tBodies[0];
        const key = (tr) => {
          const td = tr.children[idx];
          const v = td ? (td.dataset.sortValue || td.textContent.trim()) : "";
          return isNaN(v) || v === "" ? v.toLowerCase() : Number(v);
        };
        Array.from(body.rows)
          .sort((a, b) => (key(a) > key(b) ? 1 : key(a) < key(b) ? -1 : 0) * (dir === "ascending" ? 1 : -1))
          .forEach((tr) => body.appendChild(tr));
      };
      th.addEventListener("click", run);
      th.addEventListener("keydown", (e) => { if (e.key === "Enter" || e.key === " ") { e.preventDefault(); run(); } });
    });
  }

  /* ---------- Character counter + password toggle --------------------- */
  function wireSmallBits() {
    document.querySelectorAll("[data-counter-for]").forEach((out) => {
      const field = document.getElementById(out.dataset.counterFor);
      const max = field.getAttribute("maxlength");
      const update = () => {
        out.textContent = `${field.value.length} / ${max}`;
        out.classList.toggle("text-danger", field.value.length > max * 0.9);
      };
      field.addEventListener("input", update);
      update();
    });
    document.querySelectorAll("[data-toggle-password]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const f = document.getElementById(btn.dataset.togglePassword);
        const show = f.type === "password";
        f.type = show ? "text" : "password";
        btn.querySelector("i").className = `bi ${show ? "bi-eye-slash" : "bi-eye"}`;
        btn.setAttribute("aria-label", show ? "Hide password" : "Show password");
      });
    });
  }

  /** Phone cards: give every cell of a .table-stack table a data-label taken from its column header
      (the real app writes these in the JSP; here some rows are rendered by script, so label them on change). */
  function wireStackLabels() {
    document.querySelectorAll("table.table-stack").forEach((table) => {
      const labels = Array.from(table.querySelectorAll("thead th")).map((th) => th.textContent.trim());
      const label = () => table.querySelectorAll("tbody tr").forEach((tr) => {
        if (tr.querySelector("td[colspan]")) return;
        tr.querySelectorAll(":scope > td").forEach((td, i) => {
          if (!td.hasAttribute("data-label") && labels[i]) td.setAttribute("data-label", labels[i]);
        });
      });
      label();
      const body = table.querySelector("tbody");
      if (body) new MutationObserver(label).observe(body, { childList: true });
    });
  }

  window.VRS = { state, toast, handlers: {} };

  document.addEventListener("DOMContentLoaded", () => {
    buildSwitcher();
    applyState();      // first, so counters etc. see the state's values
    wireForms();
    wireSort();
    wireSmallBits();
    wireStackLabels();
  });
})();
