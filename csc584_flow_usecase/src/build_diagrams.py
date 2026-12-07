#!/usr/bin/env python3
"""Builds the VRS flowcharts and use case diagram as SVG (standard library only).

Usage:  python3 csc584_flow_usecase/src/build_diagrams.py
Output: csc584_flow_usecase/svg/*.svg   (PNG export: see ../NOTES.md)

Edit the node/edge lists below and re-run to change a diagram.
"""
from pathlib import Path
from xml.sax.saxutils import escape

OUT = Path(__file__).resolve().parent.parent / "svg"
FONT = "Helvetica, Arial, sans-serif"

STYLE = {  # fill, stroke, text colour
    "term": ("#334155", "#1e293b", "#ffffff"),
    "proc": ("#eef4fb", "#2f5c8a", "#0f172a"),
    "io":   ("#eaf7ef", "#2f7d4f", "#0f172a"),
    "dec":  ("#fff6e0", "#b7791f", "#0f172a"),
    "err":  ("#fdecec", "#b42318", "#7a1a12"),
    "conn": ("#ffffff", "#334155", "#0f172a"),
}
SIZE = {"term": (176, 46), "proc": (186, 58), "io": (196, 58), "dec": (196, 84),
        "err": (186, 58), "conn": (32, 32)}
SKEW = 16  # parallelogram slant


class Diagram:
    def __init__(self, title, subtitle, cw, rh, mx, my, width, height):
        self.title, self.subtitle = title, subtitle
        self.cw, self.rh, self.mx, self.my = cw, rh, mx, my
        self.w, self.h = width, height
        self.nodes, self.edges, self.lanes, self.extra = {}, [], [], []

    # ---- model -------------------------------------------------------
    def xy(self, c, r):
        return self.mx + c * self.cw, self.my + r * self.rh

    def node(self, nid, kind, text, c, r, step=None):
        x, y = self.xy(c, r)
        w, h = SIZE[kind]
        self.nodes[nid] = dict(kind=kind, text=text, x=x, y=y, w=w, h=h, step=step)

    def edge(self, a, b, fs="b", ts="t", label=None, via=(), lend=False):
        self.edges.append(dict(a=a, b=b, fs=fs, ts=ts, label=label, via=list(via), lend=lend))

    def lane(self, title, c0, c1, r0, r1):
        x0 = self.mx + c0 * self.cw - self.cw / 2
        x1 = self.mx + c1 * self.cw + self.cw / 2
        self.lanes.append((title, x0, x1, self.my + r0 * self.rh, self.my + r1 * self.rh))

    # ---- geometry ----------------------------------------------------
    def port(self, nid, side):
        if isinstance(nid, tuple):          # raw point ("pt", x, y)
            return nid[1], nid[2]
        n = self.nodes[nid]
        x, y, w, h = n["x"], n["y"], n["w"], n["h"]
        if n["kind"] == "conn":
            w = h = 32
        inset = SKEW / 2 if n["kind"] == "io" else 0
        return {"t": (x, y - h / 2), "b": (x, y + h / 2),
                "l": (x - w / 2 + inset, y), "r": (x + w / 2 - inset, y)}[side]

    def route(self, e):
        p1, p2 = self.port(e["a"], e["fs"]), self.port(e["b"], e["ts"])
        vert = e["fs"] in "tb"
        if e["via"]:  # via points are given already axis-aligned
            return [p1] + e["via"] + [p2]
        (x1, y1), (x2, y2) = p1, p2
        tv = e["ts"] in "tb"
        if abs(x1 - x2) < 0.5 or abs(y1 - y2) < 0.5:
            return [p1, p2]
        if vert and tv:
            my = (y1 + y2) / 2
            return [p1, (x1, my), (x2, my), p2]
        if vert and not tv:
            return [p1, (x1, y2), p2]
        if not vert and tv:
            return [p1, (x2, y1), p2]
        mx = (x1 + x2) / 2
        return [p1, (mx, y1), (mx, y2), p2]

    # ---- rendering ---------------------------------------------------
    def text_block(self, x, y, text, color, size=12.5, weight="normal", anchor="middle"):
        lines = text.split("\n")
        lh = size * 1.22
        y0 = y - (len(lines) - 1) * lh / 2 + size * 0.36
        out = [f'<text x="{x:.1f}" y="{y0:.1f}" font-family="{FONT}" font-size="{size}" '
               f'font-weight="{weight}" fill="{color}" text-anchor="{anchor}">']
        for i, ln in enumerate(lines):
            out.append(f'<tspan x="{x:.1f}" dy="{0 if i == 0 else lh:.1f}">{escape(ln)}</tspan>')
        out.append("</text>")
        return "".join(out)

    def shape(self, n):
        k, x, y, w, h = n["kind"], n["x"], n["y"], n["w"], n["h"]
        fill, stroke, tc = STYLE[k]
        s = []
        if k == "term":
            s.append(f'<rect x="{x-w/2}" y="{y-h/2}" width="{w}" height="{h}" rx="{h/2}" '
                     f'fill="{fill}" stroke="{stroke}" stroke-width="1.6"/>')
        elif k in ("proc", "err"):
            s.append(f'<rect x="{x-w/2}" y="{y-h/2}" width="{w}" height="{h}" rx="4" '
                     f'fill="{fill}" stroke="{stroke}" stroke-width="1.6"/>')
        elif k == "io":
            pts = [(x - w/2 + SKEW, y - h/2), (x + w/2, y - h/2), (x + w/2 - SKEW, y + h/2), (x - w/2, y + h/2)]
            s.append(f'<polygon points="{" ".join(f"{a:.1f},{b:.1f}" for a, b in pts)}" '
                     f'fill="{fill}" stroke="{stroke}" stroke-width="1.6"/>')
        elif k == "dec":
            pts = [(x, y - h/2), (x + w/2, y), (x, y + h/2), (x - w/2, y)]
            s.append(f'<polygon points="{" ".join(f"{a:.1f},{b:.1f}" for a, b in pts)}" '
                     f'fill="{fill}" stroke="{stroke}" stroke-width="1.6"/>')
        elif k == "conn":
            s.append(f'<circle cx="{x}" cy="{y}" r="16" fill="{fill}" stroke="{stroke}" stroke-width="1.8"/>')
        size = 13 if k == "conn" else (11.8 if k == "dec" else (11.3 if n["text"].count("\n") >= 2 else 12.3))
        weight = "bold" if k in ("conn", "term") else "normal"
        s.append(self.text_block(x, y, n["text"], tc, size=size, weight=weight))
        if n["step"]:
            sx = x - w / 2 + (SKEW if k == "io" else 0)
            sy = y - h / 2 - 4
            if k == "dec":
                sx, sy = x - w / 2 + 18, y - h / 4 - 8
            s.append(f'<text x="{sx:.1f}" y="{sy:.1f}" font-family="{FONT}" font-size="10.5" '
                     f'font-weight="bold" fill="#64748b">{escape(n["step"])}</text>')
        return "".join(s)

    def label(self, pts, text, at_end):
        (x1, y1), (x2, y2) = (pts[-2], pts[-1]) if at_end else (pts[0], pts[1])
        horiz = abs(y1 - y2) < 0.5
        if at_end:
            lx, ly = (x2 - 10 * (1 if x2 > x1 else -1), y2 - 8) if horiz else (x2 + 6, y2 - 14)
            anchor = ("end" if x2 > x1 else "start") if horiz else "start"
        elif horiz:
            lx, ly = x1 + (12 if x2 > x1 else -12), y1 - 7
            anchor = "start" if x2 > x1 else "end"
        else:
            lx, ly = x1 + 7, y1 + (16 if y2 > y1 else -8)
            anchor = "start"
        lines = text.split("\n")
        w = max(len(l) for l in lines) * 6.6 + 6
        h = 14 * len(lines)
        rx = lx - (w if anchor == "end" else 0) - 3
        return (f'<rect x="{rx:.1f}" y="{ly-11:.1f}" width="{w:.1f}" height="{h}" fill="#ffffff" opacity="0.92"/>'
                + "".join(f'<text x="{lx:.1f}" y="{ly + i*14:.1f}" font-family="{FONT}" font-size="11.5" '
                          f'font-weight="bold" fill="#475569" text-anchor="{anchor}">{escape(l)}</text>'
                          for i, l in enumerate(lines)))

    def legend(self):
        x0, y0 = self.w - 250, 22
        items = [("term", "Start / End"), ("proc", "Process"), ("io", "Input / Output (screen)"),
                 ("dec", "Decision (Yes / No)"), ("err", "Error / feedback path"), ("conn", "Connector")]
        s = [f'<rect x="{x0-12}" y="{y0-10}" width="242" height="{len(items)*22+16}" rx="6" '
             f'fill="#ffffff" stroke="#cbd5e1"/>']
        for i, (k, t) in enumerate(items):
            fill, stroke, _ = STYLE[k]
            cy = y0 + 6 + i * 22
            if k == "term":
                s.append(f'<rect x="{x0}" y="{cy-7}" width="34" height="14" rx="7" fill="{fill}" stroke="{stroke}"/>')
            elif k in ("proc", "err"):
                s.append(f'<rect x="{x0}" y="{cy-7}" width="34" height="14" rx="2" fill="{fill}" stroke="{stroke}"/>')
            elif k == "io":
                s.append(f'<polygon points="{x0+6},{cy-7} {x0+34},{cy-7} {x0+28},{cy+7} {x0},{cy+7}" fill="{fill}" stroke="{stroke}"/>')
            elif k == "dec":
                s.append(f'<polygon points="{x0+17},{cy-8} {x0+34},{cy} {x0+17},{cy+8} {x0},{cy}" fill="{fill}" stroke="{stroke}"/>')
            else:
                s.append(f'<circle cx="{x0+17}" cy="{cy}" r="7" fill="{fill}" stroke="{stroke}"/>')
            s.append(f'<text x="{x0+46}" y="{cy+4}" font-family="{FONT}" font-size="11.5" fill="#334155">{t}</text>')
        return "".join(s)

    def svg(self):
        s = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{self.w}" height="{self.h}" '
             f'viewBox="0 0 {self.w} {self.h}">',
             '<defs><marker id="arr" viewBox="0 0 10 10" refX="9.5" refY="5" markerWidth="8" markerHeight="8" '
             'orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#334155"/></marker></defs>',
             f'<rect width="{self.w}" height="{self.h}" fill="#ffffff"/>',
             f'<text x="28" y="40" font-family="{FONT}" font-size="22" font-weight="bold" fill="#0f172a">'
             f'{escape(self.title)}</text>',
             f'<text x="28" y="64" font-family="{FONT}" font-size="13" fill="#475569">{escape(self.subtitle)}</text>']
        for t, x0, x1, y0, y1 in self.lanes:
            s.append(f'<rect x="{x0+4}" y="{y0}" width="{x1-x0-8}" height="{y1-y0}" rx="6" fill="#f8fafc" stroke="#cbd5e1"/>')
            s.append(f'<rect x="{x0+4}" y="{y0}" width="{x1-x0-8}" height="34" rx="6" fill="#e2e8f0" stroke="#cbd5e1"/>')
            s.append(self.text_block(x0 + 18, y0 + 17, t, "#0f172a", size=13.5, weight="bold", anchor="start"))
        s.extend(self.extra)
        for e in self.edges:
            pts = self.route(e)
            d = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
            s.append(f'<polyline points="{d}" fill="none" stroke="#334155" stroke-width="1.5" '
                     f'stroke-linejoin="round" marker-end="url(#arr)"/>')
        for n in self.nodes.values():
            s.append(self.shape(n))
        for e in self.edges:
            if e["label"]:
                s.append(self.label(self.route(e), e["label"], e["lend"]))
        s.append(self.legend())
        s.append("</svg>")
        return "\n".join(s)


# =====================================================================
# Flow 1: authentication, session and role routing
# =====================================================================
def flow_1():
    d = Diagram("Flow 1: Login, session and role-based routing",
                "Applicant and Administrator share one login page; AuthFilter guards every protected URL.",
                cw=250, rh=108, mx=180, my=130, width=900, height=2260)
    N, E = d.node, d.edge
    RB, LB = 800, 60  # right / left return buses
    N("s", "term", "Start", 1, 0, "1.1")
    N("sess", "dec", "Valid session\nalready exists?", 1, 1, "1.2")
    N("cB1", "conn", "B", 2, 1)
    N("login", "io", "Display Login page\n(email, password)", 1, 2, "1.3")
    N("cA2", "conn", "A", 0, 2)
    N("enter", "io", "Enter email + password,\nclick Log in", 1, 3, "1.4")
    N("cv", "dec", "Client-side valid?\n(HTML5 + JS regex)", 1, 4, "1.5")
    N("e1", "err", "Show inline field\nerrors (no request sent)", 0, 4, "1.6")
    N("post", "proc", "POST /login: CSRF token\n+ server-side validation", 1, 5, "1.7")
    N("sv", "dec", "Input valid?", 1, 6, "1.8")
    N("e2", "err", "Re-display form with\nfield errors", 2, 6, "1.9")
    N("cred", "dec", "Email found and\nBCrypt hash matches?", 1, 7, "1.10")
    N("e3", "err", "Alert: \"Email or password\nis not right\"", 2, 7, "1.11")
    N("act", "dec", "account_status\n= Active?", 1, 8, "1.12")
    N("e4", "err", "Alert: \"Your account is inactive.\nAsk the administrator.\"", 2, 8, "1.13")
    N("mk", "proc", "New session ID; store user\n+ role; timeout 15 min", 1, 9, "1.14")
    _, ymk = d.xy(1, 9)
    N("cB2", "conn", "B", 2, 9 + 50 / 108)
    N("role", "dec", "Role?", 1, 10, "1.15")
    N("app", "proc", "Redirect to Venues\n(applicant home)", 0, 11, "1.16")
    N("adm", "proc", "Redirect to Admin\nDashboard", 2, 11, "1.17")
    N("req", "proc", "User requests a\nprotected page", 1, 12, "1.18")
    N("exp", "dec", "Session expired?\n(idle > 15 min)", 1, 13, "1.19")
    N("e5", "err", "Redirect to Login:\n\"Your session ended\"", 0, 13, "1.20")
    N("cA1", "conn", "A", 0, 14)
    N("allow", "dec", "Role allowed\nfor this URL?", 1, 14, "1.21")
    N("e6", "err", "Show 403 \"No access\nto this page\"", 2, 14, "1.22")
    N("proc", "proc", "Process request\n(Servlet → Service → DAO)", 1, 15, "1.23")
    N("out", "dec", "User clicks\nLog out?", 1, 16, "1.24")
    N("inv", "proc", "Invalidate session;\nclear session cookie", 1, 17, "1.25")
    N("bye", "io", "Login page:\n\"You are logged out\"", 1, 18, "1.26")
    N("end", "term", "End", 1, 19)

    E("s", "sess")
    E("sess", "cB1", "r", "l", "Yes")
    E("sess", "login", label="No")
    E("cA2", "login", "r", "l")
    E("login", "enter")
    E("enter", "cv")
    E("cv", "e1", "l", "r", "No")
    E("e1", "enter", "t", "l")
    E("cv", "post", label="Yes")
    E("post", "sv")
    E("sv", "e2", "r", "l", "No")
    E("sv", "cred", label="Yes")
    E("cred", "e3", "r", "l", "No")
    E("cred", "act", label="Yes")
    E("act", "e4", "r", "l", "No")
    E("act", "mk", label="Yes")
    login_y = d.nodes["login"]["y"]
    for e in ("e2", "e3", "e4"):
        E(e, "login", "r", "r", via=[(RB, d.nodes[e]["y"]), (RB, login_y)])
    E("mk", "role")
    E("cB2", ("pt", d.nodes["mk"]["x"], d.nodes["cB2"]["y"]), "l", "r")
    E("role", "app", "l", "t", "Applicant")
    E("role", "adm", "r", "t", "Administrator")
    E("app", "req", "b", "t")
    E("adm", "req", "b", "t")
    E("req", "exp")
    E("exp", "e5", "l", "r", "Yes")
    E("e5", "cA1")
    E("exp", "allow", label="No")
    E("allow", "e6", "r", "l", "No")
    E("e6", "req", "r", "r", via=[(RB, d.nodes["e6"]["y"]), (RB, d.nodes["req"]["y"])])
    E("allow", "proc", label="Yes")
    E("proc", "out")
    E("out", "req", "l", "l", "No", via=[(LB, d.nodes["out"]["y"]), (LB, d.nodes["req"]["y"])])
    E("out", "inv", label="Yes")
    E("inv", "bye")
    E("bye", "end")
    return d


# =====================================================================
# Flow 2: applicant (search -> availability -> submit -> my reservations -> cancel)
# =====================================================================
def flow_2():
    d = Diagram("Flow 2: Applicant: find a venue, book it, track and cancel",
                "Part 1 (left) continues into Part 2 (right) through connector C. A booking is Approved at once when the time is free.",
                cw=232, rh=108, mx=150, my=175, width=1460, height=1985)
    N, E = d.node, d.edge
    d.extra.append(d.text_block(380, 106, "Part 1: search and check availability", "#2f5c8a", 14, "bold"))
    d.extra.append(d.text_block(1078, 106, "Part 2: book, track and cancel", "#2f5c8a", 14, "bold"))
    d.extra.append('<line x1="728" y1="96" x2="728" y2="1955" stroke="#cbd5e1" stroke-dasharray="6 6"/>')
    # Part 1 (main column 1)
    N("s", "term", "Start: applicant\nlogged in (Flow 1)", 1, 0, "2.1")
    N("srch", "io", "Venues page: keyword,\nmin capacity, date", 1, 1, "2.2")
    N("cA", "conn", "A", 2, 1)
    N("fv", "dec", "Filters valid?", 1, 2, "2.3")
    N("e1", "err", "Inline errors, e.g.\n\"Capacity must be ≥ 1\"", 0, 2, "2.4")
    N("q", "proc", "Query ACTIVE venues\nmatching the filters", 1, 3, "2.5")
    N("any", "dec", "Any venue\nfound?", 1, 4, "2.6")
    N("e2", "err", "Empty state +\n\"Clear filters\" link", 0, 4, "2.7")
    N("cA2", "conn", "A", 0, 5)
    N("cards", "io", "Venue cards; click\n\"Check availability\"", 1, 5, "2.8")
    N("det", "proc", "Load venue detail + schedule\n(approved + blocked) for date", 1, 6, "2.9")
    N("chk", "io", "Enter date, start, end,\nattendees → Check", 1, 7, "2.10")
    N("cB", "conn", "B", 2, 7)
    N("iv", "dec", "Input valid?\n(time + capacity)", 1, 8, "2.11")
    N("e3", "err", "Inline errors on\nthe invalid fields", 0, 8, "2.12")
    N("ov", "dec", "Overlaps approved\nbooking / block?", 1, 9, "2.13")
    N("e4", "err", "Show CONFLICT + clashing\nslot; \"Try another time\"", 0, 9, "2.14")
    N("cB2", "conn", "B", 0, 10)
    N("ok", "proc", "Show AVAILABLE;\n\"Continue to booking\"", 1, 10, "2.15")
    N("cC", "conn", "C", 1, 11)
    E("s", "srch"); E("cA", "srch", "l", "r"); E("srch", "fv")
    E("fv", "e1", "l", "r", "No"); E("e1", "srch", "t", "l"); E("fv", "q", label="Yes")
    E("q", "any"); E("any", "e2", "l", "r", "No"); E("e2", "cA2"); E("any", "cards", label="Yes")
    E("cards", "det"); E("det", "chk"); E("cB", "chk", "l", "r"); E("chk", "iv")
    E("iv", "e3", "l", "r", "No"); E("e3", "chk", "t", "l"); E("iv", "ov", label="Yes")
    E("ov", "e4", "l", "r", "Yes"); E("e4", "cB2"); E("ov", "ok", label="No"); E("ok", "cC")
    # Part 2 (main column 4)
    N("cC2", "conn", "C", 4, 0)
    N("form", "io", "Booking form: activity,\npurpose (≥ 3 letters) → Review", 4, 1, "2.16")
    N("cD", "conn", "D", 5, 1)
    N("sub", "io", "Click Book now →\nconfirm modal", 4, 2, "2.17")
    N("conf", "dec", "Confirmed?", 4, 3, "2.18")
    N("back", "proc", "Close modal;\nedit details", 3, 3, "2.19")
    N("post", "proc", "POST: CSRF + server checks;\nlock venue, re-check overlap", 4, 4, "2.20")
    N("free", "dec", "Valid and slot\nstill free?", 4, 5, "2.21")
    N("e5", "err", "Re-display form with\nserver error alert", 3, 5, "2.22")
    N("cD2", "conn", "D", 3, 6)
    N("ins", "proc", "INSERT reservation,\nstatus = Approved (TX)", 4, 6, "2.23")
    N("db1", "dec", "Database\nerror?", 4, 7, "2.24")
    N("e6", "err", "ROLLBACK; friendly\n\"Please try again\" alert", 3, 7, "2.25")
    N("cD3", "conn", "D", 3, 8)
    N("toast", "proc", "Redirect to My Reservations\n+ \"Booking confirmed\" toast", 4, 8, "2.26")
    N("my", "io", "My Reservations: status pills,\nnotes (admin reasons)", 4, 9, "2.27")
    N("cE", "conn", "E", 5, 9)
    N("want", "dec", "Cancel a\nreservation?", 4, 10, "2.28")
    N("end", "term", "End", 5, 10)
    N("elig", "dec", "Own, upcoming\nand Approved?", 4, 11, "2.29")
    N("e7", "err", "Cancel button disabled;\nserver refuses request", 5, 11, "2.30")
    N("cE2", "conn", "E", 5, 12)
    N("modal", "io", "Cancel modal: reason\n(required) → Confirm", 4, 12, "2.31")
    N("rsn", "dec", "Reason\nentered?", 4, 13, "2.32")
    N("e8", "err", "\"Reason is required\"\n(modal stays open)", 3, 13, "2.33")
    N("upd", "proc", "UPDATE status = Cancelled,\ncancel_reason, cancelled_at", 4, 14, "2.34")
    N("db2", "dec", "Database\nerror?", 4, 15, "2.35")
    N("e9", "err", "ROLLBACK; error alert;\nstatus unchanged", 3, 15, "2.36")
    N("cE3", "conn", "E", 3, 16)
    N("done", "proc", "Success toast;\nrefresh list", 4, 16, "2.37")
    N("cE4", "conn", "E", 5, 16)
    E("cC2", "form"); E("cD", "form", "l", "r"); E("form", "sub"); E("sub", "conf")
    E("conf", "back", "l", "r", "No"); E("back", "form", "t", "l"); E("conf", "post", label="Yes")
    E("post", "free"); E("free", "e5", "l", "r", "No"); E("e5", "cD2"); E("free", "ins", label="Yes")
    E("ins", "db1"); E("db1", "e6", "l", "r", "Yes"); E("e6", "cD3"); E("db1", "toast", label="No")
    E("toast", "my"); E("cE", "my", "l", "r"); E("my", "want")
    E("want", "end", "r", "l", "No"); E("want", "elig", label="Yes")
    E("elig", "e7", "r", "l", "No"); E("e7", "cE2"); E("elig", "modal", label="Yes")
    E("modal", "rsn"); E("rsn", "e8", "l", "r", "No"); E("e8", "modal", "t", "l"); E("rsn", "upd", label="Yes")
    E("upd", "db2"); E("db2", "e9", "l", "r", "Yes"); E("e9", "cE3"); E("db2", "done", label="No")
    E("done", "cE4", "r", "l")
    return d


# =====================================================================
# Flow 3: administrator (bookings, venues, blocked periods, report, users)
# =====================================================================
def flow_3():
    d = Diagram("Flow 3: Administrator: bookings, venues, blocked periods, report and users",
                "One swimlane per admin module. Every lane returns to the dashboard through connector D. Only administrators create accounts.",
                cw=260, rh=110, mx=135, my=130, width=3920, height=1740)
    N, E = d.node, d.edge
    top = 2.62
    d.lane("(a) Bookings (approved at once)", 0, 3, top, 14.25)
    d.lane("(b) Venues", 4, 6, top, 14.25)
    d.lane("(c) Blocked periods", 7, 9, top, 14.25)
    d.lane("(d) Report", 10, 11, top, 14.25)
    d.lane("(e) Users (no self-registration)", 12, 14, top, 14.25)
    N("s", "term", "Start: admin logged\nin (Flow 1)", 6, 0, "3.1")
    N("dash", "io", "Admin Dashboard: KPIs,\nlatest bookings + blocks", 6, 1, "3.2")
    N("cD", "conn", "D", 8, 1)
    N("menu", "dec", "Choose menu", 6, 2 - 0.12, "3.3")
    E("s", "dash"); E("cD", "dash", "l", "r"); E("dash", "menu")
    bus_y = d.my + 2.42 * d.rh
    mx_ = d.nodes["menu"]["x"]
    r = 3.75
    # (a) Bookings: cancel with a reason (col 1) or book for a user (col 2)
    N("a1", "io", "Bookings list: upcoming\nApproved, search", 1, r, "3a.1")
    N("a2", "dec", "Action?", 1, r + 1, "3a.2")
    N("a3", "io", "Cancel modal: reason\nfor the applicant", 1, r + 2, "3a.3")
    N("a4", "dec", "Reason given?\n(5 to 255 chars)", 1, r + 3, "3a.4")
    N("a5", "err", "Inline error;\nmodal stays open", 0, r + 3, "3a.5")
    N("a6", "proc", "BEGIN; lock venue\nand booking rows", 1, r + 4, "3a.6")
    N("a7", "dec", "Still Approved\nand upcoming?", 1, r + 5, "3a.7")
    N("a8", "err", "ROLLBACK; \"already\ncancelled / started\"", 0, r + 5, "3a.8")
    N("a9", "proc", "status = Cancelled + reason;\nlog action; COMMIT", 1, r + 6, "3a.9")
    N("a10", "io", "Book for a user form:\napplicant, venue, time, details", 2, r + 2, "3a.10")
    N("a11", "dec", "Valid? (active applicant,\ntime, ≥ 3 letters)", 2, r + 3, "3a.11")
    N("a12", "err", "Inline errors;\nform shown again", 3, r + 3, "3a.12")
    N("a13", "proc", "BEGIN; lock venue;\nfind clashes", 2, r + 4, "3a.13")
    N("a14", "dec", "Clashes with a\nblocked period?", 2, r + 5, "3a.14")
    N("a15", "err", "ROLLBACK; \"change the\nblocked period first\"", 3, r + 5, "3a.15")
    N("a16", "dec", "Clashes with\nApproved bookings?", 2, r + 6, "3a.16")
    N("a17", "io", "Form lists the clashes;\nadmin gives one reason", 3, r + 6, "3a.17")
    N("a18", "dec", "Reason given and\nsame clashes?", 3, r + 7, "3a.18")
    N("a19", "proc", "Cancel each clash\n(reason + action log)", 3, r + 8, "3a.19")
    N("a20", "proc", "INSERT booking Approved;\nlog \"Booked\"; COMMIT", 2, r + 8, "3a.20")
    N("a21", "proc", "Toast; list refreshed;\napplicant sees the change", 1, r + 9, "3a.21")
    N("aD", "conn", "D", 1, r + 10)
    E("menu", "a1", "b", "t", "Bookings", via=[(mx_, bus_y), (d.nodes["a1"]["x"], bus_y)], lend=True)
    E("a1", "a2"); E("a2", "a3", label="Cancel"); E("a2", "a10", "r", "t", "Book for a user")
    E("a3", "a4"); E("a4", "a5", "l", "r", "No"); E("a5", "a3", "t", "l"); E("a4", "a6", label="Yes")
    E("a6", "a7"); E("a7", "a8", "l", "r", "No"); E("a7", "a9", label="Yes")
    E("a8", "a21", "b", "l"); E("a9", "a21")
    E("a10", "a11"); E("a11", "a12", "r", "l", "No"); E("a12", "a10", "t", "r"); E("a11", "a13", label="Yes")
    E("a13", "a14"); E("a14", "a15", "r", "l", "Yes"); E("a14", "a16", label="No")
    xr = d.nodes["a15"]["x"] + 114
    E("a15", "a10", "r", "r", via=[(xr, d.nodes["a15"]["y"]), (xr, d.nodes["a10"]["y"])])
    E("a16", "a17", "r", "l", "Yes"); E("a16", "a20", label="No")
    E("a17", "a18")
    E("a18", "a17", "r", "r", "No", via=[(xr, d.nodes["a18"]["y"]), (xr, d.nodes["a17"]["y"])])
    E("a18", "a19", label="Yes"); E("a19", "a20", "l", "r")
    E("a20", "a21", "b", "r"); E("a21", "aD")
    # (b) Venues
    N("b1", "io", "Venues tab: table with\nActive/Inactive badges", 5, r, "3b.1")
    N("b2", "dec", "Action?", 5, r + 1, "3b.2")
    N("b3", "io", "Add / Edit modal\n(Edit is pre-filled)", 5, r + 2, "3b.3")
    N("b4", "dec", "Fields valid?\n(capacity > 0)", 5, r + 3, "3b.4")
    N("b5", "err", "Inline errors;\nmodal stays open", 4, r + 3, "3b.5")
    N("b6", "dec", "venue_code\nunique?", 5, r + 4, "3b.6")
    N("b7", "err", "\"Venue code\nalready exists\"", 4, r + 4, "3b.7")
    N("b8", "proc", "INSERT or UPDATE venue\n(PreparedStatement)", 5, r + 5, "3b.8")
    N("b9", "io", "Deactivate confirm\nmodal (soft delete)", 6, r + 2, "3b.9")
    N("b10", "dec", "Confirmed?", 6, r + 3, "3b.10")
    N("b11", "proc", "UPDATE venues\nSET is_active = 0", 6, r + 4, "3b.11")
    N("b12", "proc", "Success toast;\nrefresh table", 5, r + 6, "3b.12")
    N("bD", "conn", "D", 5, r + 7)
    E("menu", "b1", "b", "t", "Venues", via=[(mx_, bus_y), (d.nodes["b1"]["x"], bus_y)], lend=True)
    E("b1", "b2"); E("b2", "b3", label="Add / Edit"); E("b2", "b9", "r", "t", "Deactivate")
    E("b3", "b4"); E("b4", "b5", "l", "r", "No"); E("b5", "b3", "t", "l"); E("b4", "b6", label="Yes")
    xl = d.nodes["b7"]["x"] - 114
    E("b6", "b7", "l", "r", "No")
    E("b7", "b3", "l", "l", via=[(xl, d.nodes["b7"]["y"]), (xl, d.nodes["b3"]["y"])])
    E("b6", "b8", label="Yes"); E("b8", "b12")
    xb = d.nodes["b10"]["x"] + 114
    E("b10", "b1", "r", "r", "No", via=[(xb, d.nodes["b10"]["y"]), (xb, d.nodes["b1"]["y"])])
    E("b9", "b10"); E("b10", "b11", label="Yes"); E("b11", "b12", "b", "r"); E("b12", "bD")
    # (c) Blocked periods
    N("c1", "io", "Blocked periods tab:\ntable", 8, r, "3c.1")
    N("c2", "dec", "Action?", 8, r + 1, "3c.2")
    N("c3", "io", "Add / Edit modal: venue,\nstart, end, reason", 8, r + 2, "3c.3")
    N("c4", "dec", "Valid? (end > start,\nreason given)", 8, r + 3, "3c.4")
    N("c5", "err", "Inline errors;\nmodal stays open", 7, r + 3, "3c.5")
    N("c6", "dec", "Overlaps an\nAPPROVED booking?", 8, r + 4, "3c.6")
    N("c7", "err", "Error: overlaps\nbooking #ID; not saved", 7, r + 4, "3c.7")
    N("c8", "proc", "INSERT or UPDATE\nblocked period", 8, r + 5, "3c.8")
    N("c9", "io", "Delete confirm\nmodal", 9, r + 2, "3c.9")
    N("c10", "dec", "Confirmed?", 9, r + 3, "3c.10")
    N("c11", "proc", "DELETE blocked\nperiod", 9, r + 4, "3c.11")
    N("c12", "proc", "Success toast;\nrefresh table", 8, r + 6, "3c.12")
    N("cD2", "conn", "D", 8, r + 7)
    E("menu", "c1", "b", "t", "Blocked periods", via=[(mx_, bus_y), (d.nodes["c1"]["x"], bus_y)], lend=True)
    E("c1", "c2"); E("c2", "c3", label="Add / Edit"); E("c2", "c9", "r", "t", "Delete")
    E("c3", "c4"); E("c4", "c5", "l", "r", "No"); E("c5", "c3", "t", "l"); E("c4", "c6", label="Yes")
    xl = d.nodes["c7"]["x"] - 114
    E("c6", "c7", "l", "r", "Yes")
    E("c7", "c3", "l", "l", via=[(xl, d.nodes["c7"]["y"]), (xl, d.nodes["c3"]["y"])])
    E("c6", "c8", label="No"); E("c8", "c12")
    xc = d.nodes["c10"]["x"] + 114
    E("c10", "c1", "r", "r", "No", via=[(xc, d.nodes["c10"]["y"]), (xc, d.nodes["c1"]["y"])])
    E("c9", "c10"); E("c10", "c11", label="Yes"); E("c11", "c12", "b", "r"); E("c12", "cD2")
    # (d) Report
    N("d1", "io", "Report filters: venue, status,\ndate range, keyword", 10, r, "3d.1")
    N("d2", "dec", "Filters valid?\n(from ≤ to)", 10, r + 1, "3d.2")
    N("d3", "err", "Inline error on\nthe date range", 11, r + 1, "3d.3")
    N("d4", "proc", "SELECT + ORDER BY;\nOFFSET n ROWS\nFETCH NEXT 10 ROWS ONLY", 10, r + 2, "3d.4")
    N("d5", "io", "Summary chips + sortable,\npaginated table", 10, r + 3, "3d.5")
    N("d6", "dec", "Next action?", 10, r + 4, "3d.6")
    N("d7", "proc", "Print view (print CSS);\nbrowser \"Save as PDF\"", 10, r + 5, "3d.7")
    N("dD", "conn", "D", 10, r + 6)
    E("menu", "d1", "b", "t", "Report", via=[(mx_, bus_y), (d.nodes["d1"]["x"], bus_y)], lend=True)
    E("d1", "d2"); E("d2", "d3", "r", "l", "No"); E("d3", "d1", "t", "r"); E("d2", "d4", label="Yes")
    E("d4", "d5"); E("d5", "d6")
    E("d6", "d4", "r", "r", "Sort / page /\nsearch",
      via=[(d.nodes["d3"]["x"], d.nodes["d6"]["y"]), (d.nodes["d3"]["x"], d.nodes["d4"]["y"])])
    E("d6", "d7", label="Print"); E("d7", "dD")
    # (e) Users: account management (only administrators create accounts)
    N("e1", "io", "Users table: role +\nActive/Inactive badges", 13, r, "3e.1")
    N("e2", "dec", "Action?", 13, r + 1, "3e.2")
    N("e3", "io", "Add / Edit modal (first\npassword when adding)", 13, r + 2, "3e.3")
    N("e4", "dec", "Valid? (email, role,\npassword rule)", 13, r + 3, "3e.4")
    N("e5", "err", "Inline errors;\nmodal stays open", 12, r + 3, "3e.5")
    N("e6", "dec", "Email unique and\nnot own role/status?", 13, r + 4, "3e.6")
    N("e7", "err", "\"Already registered\" /\n\"cannot change yourself\"", 12, r + 4, "3e.7")
    N("e8", "proc", "INSERT (BCrypt hash)\nor UPDATE user", 13, r + 5, "3e.8")
    N("e9", "io", "Reset password or\nDeactivate modal", 14, r + 2, "3e.9")
    N("e10", "dec", "Valid and not\nown account?", 14, r + 3, "3e.10")
    N("e11", "proc", "UPDATE password_hash\nor account_status", 14, r + 4, "3e.11")
    N("e12", "proc", "Toast; changed user is\nlogged out at next click", 13, r + 6, "3e.12")
    N("eD", "conn", "D", 13, r + 7)
    E("menu", "e1", "b", "t", "Users", via=[(mx_, bus_y), (d.nodes["e1"]["x"], bus_y)], lend=True)
    E("e1", "e2"); E("e2", "e3", label="Add / Edit"); E("e2", "e9", "r", "t", "Reset / Deactivate")
    E("e3", "e4"); E("e4", "e5", "l", "r", "No"); E("e5", "e3", "t", "l"); E("e4", "e6", label="Yes")
    xl = d.nodes["e7"]["x"] - 114
    E("e6", "e7", "l", "r", "No")
    E("e7", "e3", "l", "l", via=[(xl, d.nodes["e7"]["y"]), (xl, d.nodes["e3"]["y"])])
    E("e6", "e8", label="Yes"); E("e8", "e12")
    xe = d.nodes["e10"]["x"] + 114
    E("e10", "e9", "r", "r", "No", via=[(xe, d.nodes["e10"]["y"]), (xe, d.nodes["e9"]["y"])])
    E("e9", "e10"); E("e10", "e11", label="Yes"); E("e11", "e12", "b", "r"); E("e12", "eD")
    return d


# =====================================================================
# Use case diagram
# =====================================================================
def use_case():
    W, H = 1320, 920
    s = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">',
         '<defs><marker id="open" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="10" markerHeight="10" '
         'orient="auto"><path d="M0,0 L11,6 L0,12" fill="none" stroke="#334155" stroke-width="1.4"/></marker></defs>',
         f'<rect width="{W}" height="{H}" fill="#ffffff"/>',
         f'<text x="28" y="40" font-family="{FONT}" font-size="22" font-weight="bold" fill="#0f172a">'
         'Use case diagram: Venue Reservation System</text>',
         f'<text x="28" y="64" font-family="{FONT}" font-size="13" fill="#475569">'
         'Two actors, one system boundary. Dashed arrows show «include» and «extend» relationships. Accounts are created by administrators only.</text>',
         '<rect x="255" y="88" width="810" height="800" rx="10" fill="#f8fafc" stroke="#334155" stroke-width="1.6"/>',
         f'<text x="660" y="116" font-family="{FONT}" font-size="15" font-weight="bold" fill="#0f172a" '
         'text-anchor="middle">Venue Reservation System (VRS)</text>']
    uc = {}
    def U(k, text, x, y, w=190, h=52):
        uc[k] = (x, y, w, h, text)
    U("login", "Log in", 660, 165)
    U("logout", "Log out", 660, 240)
    U("conf", "Detect conflicts\n(overlap rule)", 660, 600, 200, 58)
    left = [("browse", "Browse / search\nactive venues"), ("detail", "View venue details\n& schedule"),
            ("avail", "Check availability"), ("submit", "Book a venue\n(approved at once)"),
            ("mine", "View my reservations"), ("cancel", "Cancel reservation")]
    for i, (k, t) in enumerate(left):
        U(k, t, 385, 380 + i * 88)
    right = [("dash", "View dashboard"), ("bookings", "View upcoming\nbookings"), ("cancelb", "Cancel booking\n(reason required)"),
             ("book", "Book for a user"), ("venues", "Manage venues\n(add, edit, deactivate)"),
             ("blocked", "Manage blocked\nperiods"), ("users", "Manage users (add, role,\nreset password, deactivate)"),
             ("report", "View / print report")]
    for i, (k, t) in enumerate(right):
        U(k, t, 935, 392 + i * 66, 210 if k == "users" else 190)

    def edge_pt(k, side):
        x, y, w, h, _ = uc[k]
        return {"l": (x - w / 2, y), "r": (x + w / 2, y), "t": (x, y - h / 2), "b": (x, y + h / 2)}[side]

    def actor(x, y, name):
        return (f'<g stroke="#0f172a" stroke-width="2" fill="none"><circle cx="{x}" cy="{y-46}" r="14"/>'
                f'<line x1="{x}" y1="{y-32}" x2="{x}" y2="{y+6}"/><line x1="{x-22}" y1="{y-18}" x2="{x+22}" y2="{y-18}"/>'
                f'<line x1="{x}" y1="{y+6}" x2="{x-18}" y2="{y+36}"/><line x1="{x}" y1="{y+6}" x2="{x+18}" y2="{y+36}"/></g>'
                f'<text x="{x}" y="{y+58}" font-family="{FONT}" font-size="14" font-weight="bold" fill="#0f172a" '
                f'text-anchor="middle">{name}</text>')

    ax, ay, bx, by = 120, 420, 1200, 420
    assoc = []
    for k in ["login", "logout"] + [k for k, _ in left]:
        x, y = edge_pt(k, "l")
        assoc.append((ax + 26, ay - 12, x, y))
    for k in ["login", "logout"] + [k for k, _ in right]:
        x, y = edge_pt(k, "r")
        assoc.append((bx - 26, by - 12, x, y))
    for x1, y1, x2, y2 in assoc:
        s.append(f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="#64748b" stroke-width="1.3"/>')

    def dashed(p, q, label, lx, ly, curve=None):
        if curve:
            path = f'M{p[0]},{p[1]} Q{curve[0]},{curve[1]} {q[0]},{q[1]}'
        else:
            path = f'M{p[0]},{p[1]} L{q[0]},{q[1]}'
        s.append(f'<path d="{path}" fill="none" stroke="#334155" stroke-width="1.4" stroke-dasharray="6 4" '
                 'marker-end="url(#open)"/>')
        s.append(f'<text x="{lx}" y="{ly}" font-family="{FONT}" font-size="11.5" fill="#334155" '
                 f'text-anchor="middle">{label}</text>')

    inc, ext = "«include»", "«extend»"
    dashed(edge_pt("avail", "r"), (566, 588), inc, 520, 560)
    dashed(edge_pt("submit", "r"), (562, 610), inc, 520, 650)
    dashed(edge_pt("book", "l"), (758, 594), inc, 800, 582)
    dashed(edge_pt("blocked", "l"), (754, 612), inc, 770, 690)
    dashed(edge_pt("submit", "t"), edge_pt("avail", "b"), inc, 330, 594)
    dashed(edge_pt("cancel", "t"), edge_pt("mine", "b"), ext, 330, 770)
    dashed(edge_pt("cancelb", "t"), edge_pt("bookings", "b"), ext, 990, 495)
    dashed(edge_pt("cancelb", "b"), edge_pt("book", "t"), ext, 990, 561)

    for k, (x, y, w, h, t) in uc.items():
        fill = "#fff6e0" if k == "conf" else "#eef4fb"
        stroke = "#b7791f" if k == "conf" else "#2f5c8a"
        s.append(f'<ellipse cx="{x}" cy="{y}" rx="{w/2}" ry="{h/2}" fill="{fill}" stroke="{stroke}" stroke-width="1.6"/>')
        lines = t.split("\n")
        y0 = y - (len(lines) - 1) * 7.5 + 4.5
        s.append(f'<text font-family="{FONT}" font-size="12.5" fill="#0f172a" text-anchor="middle">' +
                 "".join(f'<tspan x="{x}" y="{y0 + i*15}">{escape(l)}</tspan>' for i, l in enumerate(lines)) +
                 '</text>')
    s.append(actor(ax, ay, "Applicant"))
    s.append(f'<text x="{ax}" y="{ay+76}" font-family="{FONT}" font-size="11.5" fill="#475569" '
             'text-anchor="middle">(student or staff)</text>')
    s.append(actor(bx, by, "Administrator"))
    s.append("</svg>")
    return "\n".join(s)


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name, fn in [("flow_1_auth", flow_1), ("flow_2_applicant", flow_2), ("flow_3_admin", flow_3)]:
        (OUT / f"{name}.svg").write_text(fn().svg(), encoding="utf-8")
    (OUT / "use_case.svg").write_text(use_case(), encoding="utf-8")
    print("SVG files written to", OUT)
