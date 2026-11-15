/* =====================================================================
   VRS: small browser-side helpers (the server repeats every check).
   - Bootstrap validation styling for forms with class "needs-validation"
   - data-min-date="YYYY-MM-DD" on date inputs (no past dates)
   - Toasts: VRS.toast(text, type); a server Flash message (#flash) is shown on load
   - Sortable table headers (th.sortable), character counters, show/hide password
   ===================================================================== */
(function () {
  "use strict";

  const TOAST_STYLE = {
    success: { cls: "text-bg-success", icon: "bi-check-circle-fill" },
    danger: { cls: "text-bg-danger", icon: "bi-exclamation-octagon-fill" },
    warning: { cls: "text-bg-warning", icon: "bi-exclamation-triangle-fill" },
    info: { cls: "text-bg-primary", icon: "bi-info-circle-fill" },
  };

  /** Shows a toast. The text is inserted as text, never as HTML. */
  function toast(text, type) {
    const style = TOAST_STYLE[type] || TOAST_STYLE.success;
    let box = document.querySelector(".toast-container");
    if (!box) {
      box = document.createElement("div");
      box.className = "toast-container position-fixed top-0 end-0 p-3";
      document.body.appendChild(box);
    }
    const el = document.createElement("div");
    el.className = `toast vrs-toast align-items-center ${style.cls}`;
    el.setAttribute("role", type === "danger" ? "alert" : "status");
    el.setAttribute("aria-live", type === "danger" ? "assertive" : "polite");
    el.setAttribute("aria-atomic", "true");
    el.innerHTML =
      `<div class="d-flex"><div class="toast-body"><i class="bi ${style.icon}" aria-hidden="true"></i><div></div></div>` +
      `<button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button></div>`;
    el.querySelector(".toast-body div").textContent = text;
    box.appendChild(el);
    el.addEventListener("hidden.bs.toast", () => el.remove());
    new bootstrap.Toast(el, { delay: 6000 }).show();
  }

  function wireForms() {
    document.querySelectorAll("form.needs-validation").forEach((form) => {
      form.addEventListener("submit", (ev) => {
        form.querySelectorAll("[data-min-date]").forEach((el) => {
          el.setCustomValidity(el.value && el.value < el.dataset.minDate ? "past" : "");
        });
        // data-after="otherId": this time must be later than the other field (end after start)
        form.querySelectorAll("[data-after]").forEach((el) => {
          const other = document.getElementById(el.dataset.after);
          el.setCustomValidity(el.value && other && other.value && el.value <= other.value ? "order" : "");
        });
        // data-same-as="otherId": confirm-password field must equal the other field
        form.querySelectorAll("[data-same-as]").forEach((el) => {
          const other = document.getElementById(el.dataset.sameAs);
          el.setCustomValidity(other && !other.closest(".d-none") && el.value !== other.value ? "mismatch" : "");
        });
        // data-after-or-equal="otherId": this date must not be before the other one (report To >= From)
        form.querySelectorAll("[data-after-or-equal]").forEach((el) => {
          const other = document.getElementById(el.dataset.afterOrEqual);
          el.setCustomValidity(el.value && other && other.value && el.value < other.value ? "order" : "");
        });
        // server-rendered errors are cleared once the user tries again
        form.querySelectorAll(".is-invalid").forEach((el) => el.classList.remove("is-invalid"));
        if (!form.checkValidity()) {
          ev.preventDefault();
          ev.stopPropagation();
          const first = form.querySelector(":invalid");
          if (first) first.focus();
        }
        form.classList.add("was-validated");
      });
    });
  }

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
        th.querySelector(".sort-icon").className = `bi ${dir === "ascending" ? "bi-sort-up" : "bi-sort-down"} sort-icon`;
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

  /** Cancel modal (My Reservations): copy the clicked row's details into the modal. */
  function wireCancelModal() {
    const modal = document.getElementById("cancelModal");
    if (!modal) return;
    modal.addEventListener("show.bs.modal", (ev) => {
      const b = ev.relatedTarget;
      if (!b) return;
      modal.querySelector("[name=reservationId]").value = b.dataset.id;
      modal.querySelector(".js-id").textContent = "#" + b.dataset.id;
      modal.querySelector(".js-activity").textContent = b.dataset.activity;
      modal.querySelector(".js-when").textContent = b.dataset.when;
    });
    modal.addEventListener("hidden.bs.modal", () => {
      const f = modal.querySelector("form");
      f.reset();
      f.classList.remove("was-validated");
    });
  }

  /**
   * Modals with data-fillable: the button that opens them carries data-fill='{"field":"value", "text:key":"..."}'.
   * Plain keys set the form field with that name; "text:key" sets the text of [data-text="key"] inside the modal.
   * data-title on the button replaces the text of .js-title. (Edit venue, Edit / Delete blocked period, Deactivate.)
   */
  function wireFillableModals() {
    document.querySelectorAll(".modal[data-fillable]").forEach((modal) => {
      modal.addEventListener("show.bs.modal", (ev) => {
        const b = ev.relatedTarget;
        if (!b || !b.dataset.fill) return;          // opened by the server (errors) -> keep what was typed
        const form = modal.querySelector("form");
        form.classList.remove("was-validated");
        form.querySelectorAll(".is-invalid").forEach((el) => el.classList.remove("is-invalid"));
        modal.querySelectorAll(".js-server-alert").forEach((el) => el.classList.add("d-none"));
        const data = JSON.parse(b.dataset.fill);
        Object.entries(data).forEach(([k, v]) => {
          if (k.startsWith("text:")) {
            modal.querySelectorAll(`[data-text="${k.slice(5)}"]`).forEach((el) => (el.textContent = v));
            return;
          }
          const el = form.elements[k];
          if (!el) return;
          if (el.type === "checkbox") el.checked = v === "true";
          else el.value = v;
        });
        if (b.dataset.title) modal.querySelector(".js-title").textContent = b.dataset.title;
        // Fields only used when adding (e.g. the first password): hidden and not required when editing
        const adding = !data.userId;
        modal.querySelectorAll(".js-new-only").forEach((box) => {
          box.classList.toggle("d-none", !adding);
          box.querySelectorAll("input").forEach((i) => { i.required = adding; if (!adding) i.value = ""; });
        });
      });
    });
  }

  window.VRS = { toast };

  document.addEventListener("DOMContentLoaded", () => {
    wireForms();
    wireSort();
    wireSmallBits();
    wireCancelModal();
    wireFillableModals();
    if (document.body.hasAttribute("data-autoprint")) setTimeout(() => window.print(), 400);
    document.querySelectorAll("[data-print]").forEach((btn) => btn.addEventListener("click", () => window.print()));
    // A modal the server wants open again (e.g. Reject with a missing remark)
    document.querySelectorAll(".modal[data-open-on-load]").forEach((m) => bootstrap.Modal.getOrCreateInstance(m).show());
    const flash = document.getElementById("flash");
    if (flash) toast(flash.dataset.text, flash.dataset.type);
  });
})();
