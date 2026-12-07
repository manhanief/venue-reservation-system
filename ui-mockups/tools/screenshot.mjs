// Takes every mockup screenshot into ../screenshots/ using the Google Chrome already on this Mac.
// No packages needed (Node 22+ has fetch and WebSocket built in).
//
//   node ui-mockups/tools/screenshot.mjs            -> all screenshots
//   node ui-mockups/tools/screenshot.mjs 5.4        -> only names starting with "5.4"
//
// Each page is opened with ?shot=1 (hides the mockup state switcher) and captured full-page.
import { spawn } from "node:child_process";
import { mkdirSync, mkdtempSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const ROOT = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const OUT = join(ROOT, "screenshots");
const CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";

// [file name, page, state, width]
const SHOTS = [
  ["5.1_login", "login.html", "", 1440],
  ["5.1_login_inline_errors", "login.html", "client", 1440],
  ["5.1_login_invalid_credentials", "login.html", "invalid", 1440],
  ["5.1_login_inactive_account", "login.html", "inactive", 1440],
  ["5.2a_venues", "venues.html", "", 1440],
  ["5.2a_venues_invalid_filters", "venues.html", "invalid", 1440],
  ["5.2a_venues_empty", "venues.html", "empty", 1440],
  ["5.2b_venue_detail_conflict", "venue_detail.html", "", 1440],
  ["5.2b_venue_detail_available", "venue_detail.html", "available", 1440],
  ["5.3_reservation_form_details", "reservation_form.html", "", 1440],
  ["5.3_reservation_form_server_error", "reservation_form.html", "servererror", 1440],
  ["5.3_reservation_form_review", "reservation_form.html", "review", 1440],
  ["5.3_reservation_form_confirm_modal", "reservation_form.html", "confirm", 1440],
  ["5.4_my_reservations", "my_reservations.html", "", 1440],
  ["5.4_my_reservations_submitted_toast", "my_reservations.html", "submitted", 1440],
  ["5.4_my_reservations_cancel_modal_error", "my_reservations.html", "cancelerror", 1440],
  ["5.4_my_reservations_cancelled_toast", "my_reservations.html", "cancelled", 1440],
  ["5.4_my_reservations_cancelled_by_admin", "my_reservations.html", "admincancel", 1440],
  ["5.5a_admin_dashboard", "admin_dashboard.html", "", 1440],
  ["5.5b_admin_bookings", "admin_bookings.html", "", 1440],
  ["5.5b_admin_bookings_cancel_modal", "admin_bookings.html", "cancel", 1440],
  ["5.5b_admin_bookings_cancel_modal_error", "admin_bookings.html", "cancelerror", 1440],
  ["5.5b_admin_bookings_replaced_toast", "admin_bookings.html", "replaced", 1440],
  ["5.5d_admin_book_for_user", "admin_book_for_user.html", "", 1440],
  ["5.5d_admin_book_for_user_clash", "admin_book_for_user.html", "clash", 1440],
  ["5.5d_admin_book_for_user_clash_reason_error", "admin_book_for_user.html", "clasherror", 1440],
  ["5.5c_admin_reports", "admin_reports.html", "", 1440],
  ["5.5c_admin_reports_filtered", "admin_reports.html", "filtered", 1440],
  ["5.6_admin_venues", "admin_venues.html", "", 1440],
  ["5.6_admin_venues_edit_code_exists", "admin_venues.html", "venueedit", 1440],
  ["5.6_admin_venues_add_capacity_error", "admin_venues.html", "venueadd", 1440],
  ["5.6_admin_venues_deactivate_modal", "admin_venues.html", "deactivate", 1440],
  ["5.6_admin_blocked_periods", "admin_venues.html", "blocked", 1440],
  ["5.6_admin_blocked_overlap_error", "admin_venues.html", "blockedadd", 1440],
  ["5.6_admin_blocked_delete_modal", "admin_venues.html", "blockeddelete", 1440],
  ["5.7_admin_users", "admin_users.html", "", 1440],
  ["5.7_admin_users_email_taken", "admin_users.html", "emailtaken", 1440],
  ["5.7_admin_users_reset_password", "admin_users.html", "resetpw", 1440],
  ["5.7_admin_users_deactivate_modal", "admin_users.html", "deactivate", 1440],
  ["phone_390_venue_detail_conflict", "venue_detail.html", "", 390],
  ["phone_390_my_reservations", "my_reservations.html", "", 390],
  ["phone_390_venues", "venues.html", "", 390],
  ["phone_390_admin_reports", "admin_reports.html", "", 390],
  ["phone_390_admin_bookings", "admin_bookings.html", "", 390],
  ["0_storyboard_index", "index.html", "", 1440],
];

const only = process.argv[2];
const jobs = SHOTS.filter(([name]) => !only || name.startsWith(only));
mkdirSync(OUT, { recursive: true });

const port = 9300 + Math.floor(Math.random() * 500);
const chrome = spawn(CHROME, ["--headless=new", "--disable-gpu", "--hide-scrollbars",
  `--remote-debugging-port=${port}`, `--user-data-dir=${mkdtempSync(join(tmpdir(), "vrs-shot-"))}`, "about:blank"], { stdio: "ignore" });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

let wsUrl;
for (let i = 0; i < 50 && !wsUrl; i++) {
  await sleep(200);
  try { wsUrl = (await (await fetch(`http://127.0.0.1:${port}/json/list`)).json()).find((t) => t.type === "page")?.webSocketDebuggerUrl; } catch {}
}
if (!wsUrl) { console.error("Could not start Google Chrome in headless mode."); chrome.kill(); process.exit(1); }
const ws = new WebSocket(wsUrl);
await new Promise((r) => ws.addEventListener("open", r));
let id = 0; const pending = new Map(); const waiters = [];
ws.addEventListener("message", (ev) => {
  const m = JSON.parse(ev.data);
  if (m.id && pending.has(m.id)) { pending.get(m.id)(m.result); pending.delete(m.id); }
  if (m.method) waiters.filter((w) => w.method === m.method).forEach((w) => w.resolve(m.params));
});
const send = (method, params = {}) => new Promise((r) => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const once = (method) => new Promise((resolve) => waiters.push({ method, resolve }));

await send("Page.enable");
for (const [name, page, state, width] of jobs) {
  const mobile = width < 768, scale = mobile ? 2 : 1;
  const url = `${pathToFileURL(join(ROOT, page)).href}?shot=1${state ? `&state=${state}` : ""}`;
  await send("Emulation.setDeviceMetricsOverride", { width, height: 900, deviceScaleFactor: scale, mobile });
  const loaded = once("Page.loadEventFired");
  await send("Page.navigate", { url });
  await Promise.race([loaded, sleep(15000)]); // never hang on one slow page
  await sleep(1300); // icons, modal fade-in, toast
  const { result } = await send("Runtime.evaluate", { expression: "Math.ceil(document.documentElement.scrollHeight)", returnByValue: true });
  const h = Math.max(result.value, mobile ? 700 : 900);
  await send("Emulation.setDeviceMetricsOverride", { width, height: h, deviceScaleFactor: scale, mobile });
  await sleep(300);
  const shot = await send("Page.captureScreenshot", { format: "png" });
  writeFileSync(join(OUT, `${name}.png`), Buffer.from(shot.data, "base64"));
  console.log(`screenshots/${name}.png  ${width}x${h}`);
}
ws.close();
chrome.kill();
