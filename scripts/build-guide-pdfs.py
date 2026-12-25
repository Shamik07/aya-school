#!/usr/bin/env python3
"""Generate Chalk & Timber branded printable PDF guides from Aya Markdown docs.

Zero third-party Python dependencies required. Uses Google Chrome / Chromium
headless print-to-pdf with self-hosted SIL OFL fonts from site/public/fonts/.

Usage:
    python3 scripts/build-guide-pdfs.py
"""

from __future__ import annotations

import html
import re
import shutil
import subprocess
import sys
import tempfile
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FONTS_DIR = ROOT / "site" / "public" / "fonts"
LOGO_SVG = ROOT / "site" / "public" / "brand" / "aya-kolam-display.svg"
OUT_DIR = ROOT / "docs" / "guides" / "pdf"


@dataclass(frozen=True)
class GuideSpec:
    source: Path
    output: str
    eyebrow: str
    title: str
    subtitle: str
    audience: str
    scope: str
    edition: str
    role_accents: bool = False
    day_cards: bool = False


GUIDES: list[GuideSpec] = [
    GuideSpec(
        source=ROOT / "docs" / "guides" / "SCHOOL_ONBOARDING_7_DAYS.md",
        output="aya-7-day-school-onboarding.pdf",
        eyebrow="Printable School Workbook",
        title="7-Day School Onboarding Checklist",
        subtitle=(
            "A calm, plain-language quick-start for principals, coordinators, "
            "and computer teachers. Start with one pilot class and go live in a week."
        ),
        audience="Principals & School Champions",
        scope="Day 0 Prep to Day 7 Proof",
        edition="Dec 2026 · Printable A4",
        day_cards=True,
    ),
    GuideSpec(
        source=ROOT / "docs" / "guides" / "ROLE_GUIDES.md",
        output="aya-role-quick-start-guide.pdf",
        eyebrow="Everyday User Handbook",
        title="Aya Role Quick-Start Guide",
        subtitle=(
            "2-minute orientation cards for every person in your school: "
            "principals, teachers, parents, students, young kids, and office staff."
        ),
        audience="All 6 Everyday Roles",
        scope="2-Min Cards · Zero Jargon",
        edition="Dec 2026 · Printable A4",
        role_accents=True,
    ),
    GuideSpec(
        source=ROOT / "stacks" / "db" / "mysql" / "README.md",
        output="aya-database-reference.pdf",
        eyebrow="Technical Architecture Reference",
        title="MySQL 8.4 Database & Migrations",
        subtitle=(
            "Schema domains, idempotent migration sequence (001 to 012), "
            "synthetic demo seed order, and multi-tenant safety rules."
        ),
        audience="Engineers & Self-Hosters",
        scope="384 Tables · 12 Migrations",
        edition="Dec 2026 · Technical A4",
    ),
    GuideSpec(
        source=ROOT / "docs" / "guides" / "DEVELOPER_SETUP.md",
        output="aya-developer-setup-guide.pdf",
        eyebrow="Contributor Field Manual",
        title="Developer Setup & First PR Guide",
        subtitle=(
            "Run the live Aya stack locally, verify every layer with one command, "
            "and follow the monorepo workflow from clone to signed-off pull request."
        ),
        audience="Developers & Contributors",
        scope="Local Stack + Make Checks",
        edition="Dec 2026 · Technical A4",
    ),
]

ROLE_COLOR_MAP = {
    "1. Principal": "#632B6C",
    "2. Teacher": "#14533D",
    "3. Parent": "#36459B",
    "4. Student": "#0E5E75",
    "5. Young Kids": "#B84A14",
    "6. Office Staff": "#2B507A",
}


def find_browser() -> str:
    candidates = [
        "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
        "/Applications/Chromium.app/Contents/MacOS/Chromium",
        shutil.which("google-chrome"),
        shutil.which("chromium"),
        shutil.which("chromium-browser"),
    ]
    for candidate in candidates:
        if candidate and Path(candidate).exists():
            return candidate
    raise RuntimeError(
        "Google Chrome or Chromium not found. Install Chrome/Chromium to generate PDFs."
    )


def render_inline(text: str) -> str:
    """Convert inline Markdown (**bold**, *italic*, `code`, [text](url)) safely."""
    placeholders: dict[str, str] = {}

    def stash(fragment: str) -> str:
        key = f"@@AYA_PH_{len(placeholders)}@@"
        placeholders[key] = fragment
        return key

    def render_label(raw: str) -> str:
        code_m = re.fullmatch(r"`([^`]+)`", raw.strip())
        if code_m:
            return f"<code>{html.escape(code_m.group(1))}</code>"
        return html.escape(raw)

    def repl_code(match: re.Match[str]) -> str:
        return stash(f"<code>{html.escape(match.group(1))}</code>")

    def repl_link(match: re.Match[str]) -> str:
        label = render_label(match.group(1))
        url = match.group(2).strip()
        if url.startswith(("https://", "http://", "mailto:")):
            return stash(
                f'<a href="{html.escape(url, quote=True)}">{label}</a>'
            )
        return stash(f'<span class="doc-ref">{label}</span>')

    text = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", repl_link, text)
    text = re.sub(r"`([^`]+)`", repl_code, text)

    # Escape remaining HTML before adding formatting tags.
    text = html.escape(text)
    text = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", text)
    text = re.sub(r"(?<!\*)\*([^*]+?)\*(?!\*)", r"<em>\1</em>", text)

    for key, fragment in placeholders.items():
        text = text.replace(key, fragment)
    return text


def is_table_sep(line: str) -> bool:
    stripped = line.strip()
    if "|" not in stripped:
        return False
    cells = [c.strip() for c in stripped.strip("|").split("|")]
    return bool(cells) and all(re.fullmatch(r":?-{3,}:?", c) for c in cells)


def split_table_row(line: str) -> list[str]:
    return [c.strip() for c in line.strip().strip("|").split("|")]


def render_sub_lists(subs: list[tuple[str, str]]) -> str:
    """Group contiguous ('ul' | 'ol', text) sub-items into nested HTML lists."""
    if not subs:
        return ""
    parts: list[str] = []
    idx = 0
    while idx < len(subs):
        kind = subs[idx][0]
        group: list[str] = []
        while idx < len(subs) and subs[idx][0] == kind:
            group.append(subs[idx][1])
            idx += 1
        items_html = "".join(f"<li>{render_inline(item)}</li>" for item in group)
        if kind == "ol":
            parts.append(f'<ol class="sub-list sub-ordered-list">{items_html}</ol>')
        else:
            parts.append(f'<ul class="sub-list">{items_html}</ul>')
    return "".join(parts)


_RE_HEADING = re.compile(r"^(#{1,6})\s+(.+)$")
_RE_HR = re.compile(r"^(?:-{3,}|\*{3,}|_{3,})$")
_RE_BULLET_START = re.compile(r"^[-*]\s+(.*)$")
_RE_ORDERED_START = re.compile(r"^(\s*)\d+\.\s+(.*)$")


def is_block_start(lines: list[str], idx: int) -> bool:
    """Return True if lines[idx] starts a Markdown block element."""
    line = lines[idx]
    stripped = line.strip()
    if not stripped:
        return False
    if _RE_HR.fullmatch(stripped):
        return True
    if stripped.startswith("```"):
        return True
    if _RE_HEADING.match(stripped):
        return True
    if "|" in stripped and idx + 1 < len(lines) and is_table_sep(lines[idx + 1]):
        return True
    if stripped.startswith(">"):
        return True
    if _RE_BULLET_START.match(line):
        return True
    if _RE_ORDERED_START.match(line):
        return True
    return False


def markdown_to_html(md_text: str, spec: GuideSpec) -> str:
    lines = md_text.splitlines()
    out: list[str] = []
    i = 0
    in_section_card = False

    def close_section_card() -> None:
        nonlocal in_section_card
        if in_section_card:
            out.append("</section>")
            in_section_card = False

    # Skip the top H1 (rendered cleanly on the full-bleed cover page).
    if lines and lines[0].startswith("# "):
        i = 1
        while i < len(lines) and not lines[i].strip():
            i += 1

    while i < len(lines):
        prev_i = i
        line = lines[i]
        stripped = line.strip()

        if not stripped:
            i += 1
            continue

        # Horizontal rule -> breathing room (skipped inside card headers).
        if _RE_HR.fullmatch(stripped):
            close_section_card()
            out.append('<hr class="section-rule" />')
            i += 1
            continue

        # Fenced code block.
        if stripped.startswith("```"):
            lang = stripped[3:].strip()
            code_lines: list[str] = []
            i += 1
            while i < len(lines) and not lines[i].strip().startswith("```"):
                code_lines.append(lines[i])
                i += 1
            if i < len(lines):
                i += 1  # consume closing fence if present
            lang_attr = f' data-lang="{html.escape(lang)}"' if lang else ""
            out.append(
                f'<pre class="code-block"{lang_attr}><code>'
                f"{html.escape(chr(10).join(code_lines))}</code></pre>"
            )
            continue

        # Headings (H1-H6).
        h_match = _RE_HEADING.match(stripped)
        if h_match:
            level = len(h_match.group(1))
            raw_title = h_match.group(2).strip()
            if level == 2 and (
                (spec.role_accents and any(raw_title.startswith(p) for p in ROLE_COLOR_MAP))
                or (spec.day_cards and (raw_title.startswith("Day ") or raw_title.startswith("Before Day 1")))
            ):
                close_section_card()
                accent = None
                card_cls = "day-card" if spec.day_cards else "role-card"
                if spec.role_accents:
                    for prefix, color in ROLE_COLOR_MAP.items():
                        if raw_title.startswith(prefix):
                            accent = color
                            break
                style_attr = (
                    f' style="--card-accent: {accent};"' if accent else ""
                )
                out.append(f'<section class="feature-card {card_cls}"{style_attr}>')
                in_section_card = True
                if spec.day_cards and raw_title.startswith("Day "):
                    parts = raw_title.split(" — ", 1)
                    if len(parts) == 2:
                        out.append(
                            f'<div class="day-heading">'
                            f'<span class="day-badge">{html.escape(parts[0])}</span>'
                            f"<h2>{render_inline(parts[1])}</h2></div>"
                        )
                    else:
                        out.append(f"<h2>{render_inline(raw_title)}</h2>")
                elif spec.day_cards and raw_title.startswith("Before Day 1"):
                    out.append(
                        f'<div class="day-heading">'
                        f'<span class="day-badge day-badge-prep">Prep</span>'
                        f"<h2>{render_inline(raw_title)}</h2></div>"
                    )
                else:
                    out.append(f"<h2>{render_inline(raw_title)}</h2>")
            else:
                if level == 2:
                    close_section_card()
                out.append(f"<h{level}>{render_inline(raw_title)}</h{level}>")
            i += 1
            continue

        # Markdown table.
        if (
            "|" in stripped
            and i + 1 < len(lines)
            and is_table_sep(lines[i + 1])
        ):
            headers = split_table_row(line)
            aligns_raw = split_table_row(lines[i + 1])
            aligns: list[str] = []
            for a in aligns_raw:
                if a.startswith(":") and a.endswith(":"):
                    aligns.append("center")
                elif a.endswith(":"):
                    aligns.append("right")
                else:
                    aligns.append("left")
            i += 2
            rows: list[list[str]] = []
            while i < len(lines) and "|" in lines[i].strip() and lines[i].strip():
                rows.append(split_table_row(lines[i]))
                i += 1
            thead = "".join(
                f'<th style="text-align:{aligns[idx] if idx < len(aligns) else "left"}">'
                f"{render_inline(cell)}</th>"
                for idx, cell in enumerate(headers)
            )
            tbody_rows = []
            for row in rows:
                tds = "".join(
                    f'<td style="text-align:{aligns[idx] if idx < len(aligns) else "left"}">'
                    f"{render_inline(cell)}</td>"
                    for idx, cell in enumerate(row)
                )
                tbody_rows.append(f"<tr>{tds}</tr>")
            out.append(
                '<div class="table-wrap"><table>'
                f"<thead><tr>{thead}</tr></thead>"
                f"<tbody>{''.join(tbody_rows)}</tbody>"
                "</table></div>"
            )
            continue

        # Blockquote.
        if stripped.startswith(">"):
            quote_lines: list[str] = []
            while i < len(lines) and lines[i].strip().startswith(">"):
                quote_lines.append(lines[i].strip()[1:].lstrip())
                i += 1
            out.append(
                f'<blockquote class="callout">'
                f"{render_inline(' '.join(quote_lines))}</blockquote>"
            )
            continue

        # Bullet / Task list (supports nested unordered & ordered sub-lists + quotes).
        if _RE_BULLET_START.match(line):
            list_items: list[tuple[str, bool, list[tuple[str, str]]]] = []
            while i < len(lines):
                cur = lines[i]
                if not cur.strip():
                    break
                top_m = _RE_BULLET_START.match(cur)
                sub_ol_m = re.match(r"^\s{2,}\d+\.\s+(.*)$", cur)
                sub_ul_m = re.match(r"^\s{2,}[-*]\s+(.*)$", cur)
                sub_q = re.match(r"^\s{2,}>\s*(.*)$", cur)
                if top_m:
                    body = top_m.group(1)
                    is_task = False
                    if body.startswith("[ ] "):
                        is_task = True
                        body = body[4:]
                    elif body.startswith("[x] ") or body.startswith("[X] "):
                        is_task = True
                        body = body[4:]
                    list_items.append((body, is_task, []))
                    i += 1
                elif sub_ol_m and list_items:
                    list_items[-1][2].append(("ol", sub_ol_m.group(1)))
                    i += 1
                elif sub_ul_m and list_items:
                    list_items[-1][2].append(("ul", sub_ul_m.group(1)))
                    i += 1
                elif sub_q and list_items:
                    quote_body = sub_q.group(1).strip()
                    if quote_body:
                        list_items[-1][2].append(("ul", f"“{quote_body}”"))
                    i += 1
                else:
                    break
            if list_items:
                has_tasks = any(t for _, t, _ in list_items)
                cls = "task-list" if has_tasks else "bullet-list"
                html_items = []
                for body, is_task, subs in list_items:
                    sub_html = render_sub_lists(subs)
                    if is_task:
                        html_items.append(
                            f'<li class="task-item">'
                            f'<span class="checkbox" aria-hidden="true"></span>'
                            f'<div class="task-body">{render_inline(body)}{sub_html}</div>'
                            f"</li>"
                        )
                    else:
                        html_items.append(f"<li>{render_inline(body)}{sub_html}</li>")
                out.append(f'<ul class="{cls}">{"".join(html_items)}</ul>')
            if i > prev_i:
                continue

        # Ordered list (supports base indentation + nested bullet & ordered sub-lists).
        ol_start_m = _RE_ORDERED_START.match(line)
        if ol_start_m:
            base_indent = len(ol_start_m.group(1))
            ol_items: list[tuple[str, list[tuple[str, str]]]] = []
            while i < len(lines):
                cur = lines[i]
                if not cur.strip():
                    break
                ol_m = _RE_ORDERED_START.match(cur)
                sub_ul_m = re.match(r"^(\s+)[-*]\s+(.*)$", cur)
                sub_q = re.match(r"^\s{2,}>\s*(.*)$", cur)
                if ol_m:
                    indent = len(ol_m.group(1))
                    if indent <= base_indent or not ol_items:
                        ol_items.append((ol_m.group(2), []))
                        i += 1
                    else:
                        ol_items[-1][1].append(("ol", ol_m.group(2)))
                        i += 1
                elif sub_ul_m and ol_items and len(sub_ul_m.group(1)) >= max(2, base_indent + 1):
                    ol_items[-1][1].append(("ul", sub_ul_m.group(2)))
                    i += 1
                elif sub_q and ol_items:
                    quote_body = sub_q.group(1).strip()
                    if quote_body:
                        ol_items[-1][1].append(("ul", f"“{quote_body}”"))
                    i += 1
                else:
                    break
            if ol_items:
                rendered_ol = [
                    f"<li>{render_inline(body)}{render_sub_lists(subs)}</li>"
                    for body, subs in ol_items
                ]
                out.append(f'<ol class="ordered-list">{"".join(rendered_ol)}</ol>')
            if i > prev_i:
                continue

        # Paragraph.
        para_lines: list[str] = []
        while i < len(lines) and lines[i].strip() and not is_block_start(lines, i):
            para_lines.append(lines[i].strip())
            i += 1
        if para_lines:
            para_text = " ".join(para_lines)
            if para_text.startswith("*") and para_text.endswith("*") and para_text.count("*") == 2:
                out.append(f'<p class="lead-note">{render_inline(para_text[1:-1])}</p>')
            else:
                out.append(f"<p>{render_inline(para_text)}</p>")

        # Mandatory loop-progress invariant: never stall at the same line index.
        if i <= prev_i:
            out.append(f"<p>{render_inline(stripped)}</p>")
            i = prev_i + 1

    close_section_card()
    return "\n".join(out)


def build_html(spec: GuideSpec, body_html: str) -> str:
    fonts_url = FONTS_DIR.as_uri()
    logo_svg = LOGO_SVG.read_text(encoding="utf-8")
    # Make cover logo crisper at larger display size.
    logo_svg = logo_svg.replace('width="72" height="72"', 'width="84" height="84"')
    escaped_title = html.escape(spec.title)
    css_title = spec.title.replace("\\", "\\\\").replace('"', '\\"')
    escaped_eyebrow = html.escape(spec.eyebrow)
    escaped_subtitle = html.escape(spec.subtitle)

    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8" />
<title>{escaped_title} — Aya School</title>
<style>
  @font-face {{
    font-family: 'Fraunces';
    src: url('{fonts_url}/Fraunces-VF.woff2') format('woff2');
    font-weight: 400 700;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Plus Jakarta Sans';
    src: url('{fonts_url}/PlusJakartaSans-Regular.woff2') format('woff2');
    font-weight: 400;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Plus Jakarta Sans';
    src: url('{fonts_url}/PlusJakartaSans-Medium.woff2') format('woff2');
    font-weight: 500;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Plus Jakarta Sans';
    src: url('{fonts_url}/PlusJakartaSans-SemiBold.woff2') format('woff2');
    font-weight: 600;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Plus Jakarta Sans';
    src: url('{fonts_url}/PlusJakartaSans-Bold.woff2') format('woff2');
    font-weight: 700;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Inter';
    src: url('{fonts_url}/Inter-Regular.woff2') format('woff2');
    font-weight: 400;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Inter';
    src: url('{fonts_url}/Inter-Medium.woff2') format('woff2');
    font-weight: 500;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Inter';
    src: url('{fonts_url}/Inter-SemiBold.woff2') format('woff2');
    font-weight: 600;
    font-style: normal;
  }}
  @font-face {{
    font-family: 'Inter';
    src: url('{fonts_url}/Inter-Bold.woff2') format('woff2');
    font-weight: 700;
    font-style: normal;
  }}

  :root {{
    --slateboard: #1F362B;
    --chalkbone: #F5EFE6;
    --cream-soft: #FAF7F2;
    --plaster-wash: #EAE1D3;
    --espresso: #231C15;
    --stone: #5C5347;
    --subtle-ink: #6B6053;
    --brass: #D8A575;
    --teak: #6F4120;
    --teak-wash: #F7EFE6;
    --border: #E0D6C7;
    --control-border: #8B7D6D;
  }}

  @page {{
    size: A4 portrait;
    margin: 16mm 14mm 15mm 14mm;
    @top-left {{
      content: "AYA SCHOOL";
      font-family: 'Inter', sans-serif;
      font-size: 7.2pt;
      font-weight: 700;
      letter-spacing: 0.14em;
      color: #6F4120;
      border-bottom: 0.6pt solid #E0D6C7;
      padding-bottom: 4pt;
      margin-bottom: 5pt;
      white-space: nowrap;
      vertical-align: bottom;
    }}
    @top-center {{
      content: "";
      border-bottom: 0.6pt solid #E0D6C7;
      padding-bottom: 4pt;
      margin-bottom: 5pt;
    }}
    @top-right {{
      content: "{css_title}";
      font-family: 'Plus Jakarta Sans', sans-serif;
      font-size: 7.5pt;
      font-weight: 500;
      color: #5C5347;
      border-bottom: 0.6pt solid #E0D6C7;
      padding-bottom: 4pt;
      margin-bottom: 5pt;
      white-space: nowrap;
      vertical-align: bottom;
    }}
    @bottom-left {{
      content: "aya.shamik.app  ·  Teach. Learn. Manage.";
      font-family: 'Inter', sans-serif;
      font-size: 7.2pt;
      color: #6B6053;
      border-top: 0.6pt solid #E0D6C7;
      padding-top: 4pt;
      white-space: nowrap;
      vertical-align: top;
    }}
    @bottom-center {{
      content: "";
      border-top: 0.6pt solid #E0D6C7;
      padding-top: 4pt;
    }}
    @bottom-right {{
      content: "Page " counter(page) " of " counter(pages);
      font-family: 'Inter', sans-serif;
      font-size: 7.2pt;
      font-weight: 600;
      color: #1F362B;
      border-top: 0.6pt solid #E0D6C7;
      padding-top: 4pt;
      white-space: nowrap;
      vertical-align: top;
    }}
  }}

  @page :first {{
    margin: 0;
    @top-left {{ content: none; border: none; }}
    @top-center {{ content: none; border: none; }}
    @top-right {{ content: none; border: none; }}
    @bottom-left {{ content: none; border: none; }}
    @bottom-center {{ content: none; border: none; }}
    @bottom-right {{ content: none; border: none; }}
  }}

  * {{
    box-sizing: border-box;
    -webkit-print-color-adjust: exact !important;
    print-color-adjust: exact !important;
  }}

  body {{
    margin: 0;
    font-family: 'Plus Jakarta Sans', system-ui, sans-serif;
    font-size: 8.6pt;
    line-height: 1.44;
    color: var(--espresso);
    background: #FFFFFF;
  }}

  /* ===== Full-Bleed Chalk & Timber Cover ===== */
  .cover {{
    width: 210mm;
    height: 297mm;
    background: var(--slateboard);
    color: var(--chalkbone);
    padding: 22mm 20mm 18mm 20mm;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    position: relative;
    overflow: hidden;
    page-break-after: always;
    break-after: page;
  }}
  .cover::before {{
    content: "";
    position: absolute;
    inset: 0;
    background-image: radial-gradient(rgba(216, 165, 117, 0.22) 1.4px, transparent 1.4px);
    background-size: 24px 24px;
    opacity: 0.65;
    pointer-events: none;
  }}
  .cover::after {{
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 6pt;
    background: linear-gradient(90deg, #D8A575 0%, #B87D4B 55%, #D8A575 100%);
  }}
  .cover-inner {{
    position: relative;
    z-index: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    height: 100%;
  }}
  .cover-brand {{
    display: flex;
    align-items: center;
    gap: 14pt;
  }}
  .cover-logo {{
    border: 1pt solid rgba(216, 165, 117, 0.45);
    border-radius: 18pt;
    padding: 4pt;
    background: #1A2F25;
    display: flex;
  }}
  .cover-wordmark {{
    display: flex;
    flex-direction: column;
    gap: 2pt;
  }}
  .cover-wordmark strong {{
    font-family: 'Fraunces', Georgia, serif;
    font-size: 24pt;
    font-weight: 600;
    letter-spacing: -0.02em;
    color: var(--chalkbone);
    line-height: 1;
  }}
  .cover-wordmark span {{
    font-family: 'Inter', sans-serif;
    font-size: 8.5pt;
    font-weight: 600;
    letter-spacing: 0.16em;
    text-transform: uppercase;
    color: var(--brass);
  }}
  .cover-hero {{
    margin-top: 26mm;
    max-width: 158mm;
  }}
  .cover-eyebrow {{
    display: inline-block;
    font-family: 'Inter', sans-serif;
    font-size: 8.5pt;
    font-weight: 700;
    letter-spacing: 0.16em;
    text-transform: uppercase;
    color: var(--slateboard);
    background: var(--brass);
    padding: 4.5pt 10pt;
    border-radius: 999px;
    margin-bottom: 14pt;
  }}
  .cover-title {{
    font-family: 'Fraunces', Georgia, serif;
    font-size: 38pt;
    font-weight: 600;
    line-height: 1.07;
    letter-spacing: -0.025em;
    margin: 0 0 14pt 0;
    color: var(--chalkbone);
  }}
  .cover-subtitle {{
    font-size: 12pt;
    line-height: 1.55;
    color: rgba(245, 239, 230, 0.86);
    margin: 0;
    max-width: 142mm;
  }}
  .cover-divider {{
    width: 56mm;
    height: 2pt;
    background: var(--brass);
    margin: 18pt 0 0 0;
    border: none;
  }}
  .cover-meta {{
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10pt;
    border-top: 0.8pt solid rgba(216, 165, 117, 0.35);
    border-bottom: 0.8pt solid rgba(216, 165, 117, 0.35);
    padding: 12pt 0;
    margin-bottom: 12pt;
  }}
  .meta-item span {{
    display: block;
    font-family: 'Inter', sans-serif;
    font-size: 7pt;
    font-weight: 700;
    letter-spacing: 0.13em;
    text-transform: uppercase;
    color: var(--brass);
    margin-bottom: 3pt;
  }}
  .meta-item strong {{
    font-size: 9.5pt;
    font-weight: 600;
    color: var(--chalkbone);
  }}
  .cover-footer {{
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-family: 'Inter', sans-serif;
    font-size: 8pt;
    color: rgba(245, 239, 230, 0.72);
  }}
  .cover-footer a {{
    color: var(--brass);
    text-decoration: none;
    font-weight: 600;
  }}

  /* ===== Interior Content ===== */
  .content {{
    padding-top: 2pt;
  }}
  .lead-note {{
    background: var(--cream-soft);
    border: 0.8pt solid var(--border);
    border-left: 3pt solid var(--slateboard);
    border-radius: 6pt;
    padding: 9pt 12pt;
    font-size: 9.3pt;
    color: var(--stone);
    margin: 0 0 12pt 0;
  }}
  h2 {{
    font-family: 'Fraunces', Georgia, serif;
    font-size: 13.5pt;
    font-weight: 600;
    letter-spacing: -0.015em;
    color: var(--slateboard);
    margin: 10pt 0 4.5pt 0;
    line-height: 1.18;
    break-after: avoid;
    page-break-after: avoid;
  }}
  h2 + p {{
    break-after: avoid;
    page-break-after: avoid;
  }}
  h3 {{
    font-family: 'Plus Jakarta Sans', sans-serif;
    font-size: 11pt;
    font-weight: 700;
    color: var(--teak);
    margin: 12pt 0 5pt 0;
    break-after: avoid;
    page-break-after: avoid;
  }}
  h4 {{
    font-size: 9.6pt;
    font-weight: 700;
    color: var(--espresso);
    margin: 9pt 0 4pt 0;
    break-after: avoid;
  }}
  p {{
    margin: 0 0 7pt 0;
  }}
  strong {{
    color: #1A140F;
    font-weight: 700;
  }}
  a {{
    color: var(--teak);
    text-decoration: underline;
    text-decoration-color: rgba(111, 65, 32, 0.35);
    text-underline-offset: 2pt;
  }}
  code {{
    font-family: 'SFMono-Regular', ui-monospace, Menlo, monospace;
    font-size: 8.1pt;
    background: var(--cream-soft);
    border: 0.5pt solid var(--border);
    border-radius: 3pt;
    padding: 0.5pt 3.5pt;
    color: #1F362B;
    display: inline;
    white-space: nowrap;
  }}
  .doc-ref {{
    font-weight: 600;
    color: var(--slateboard);
  }}
  .section-rule {{
    border: none;
    border-top: 0.6pt solid var(--border);
    margin: 6pt 0;
  }}

  /* ===== Feature Cards (Role & Day Guides) ===== */
  .feature-card {{
    background: #FFFFFF;
    border: 0.8pt solid var(--border);
    border-left: 3.5pt solid var(--card-accent, var(--slateboard));
    border-radius: 7pt;
    padding: 7.5pt 11pt 5.5pt 11pt;
    margin: 0 0 6.5pt 0;
    break-inside: avoid;
    page-break-inside: avoid;
  }}
  .feature-card h2 {{
    margin: 0 0 3.5pt 0;
    font-size: 12pt;
    color: var(--card-accent, var(--slateboard));
  }}
  .day-heading {{
    display: flex;
    align-items: center;
    gap: 7pt;
    margin-bottom: 3.5pt;
  }}
  .day-heading h2 {{
    margin: 0;
    font-size: 11pt;
    color: var(--slateboard);
  }}
  .day-badge {{
    display: inline-block;
    font-family: 'Inter', sans-serif;
    font-size: 6.7pt;
    font-weight: 700;
    letter-spacing: 0.08em;
    text-transform: uppercase;
    background: var(--slateboard);
    color: var(--chalkbone);
    padding: 2pt 6pt;
    border-radius: 999px;
    white-space: nowrap;
  }}
  .day-badge-prep {{
    background: var(--teak);
  }}
  .day-card {{
    background: #FFFDFB;
  }}

  /* ===== Lists & Printable Checkboxes ===== */
  .ordered-list {{
    break-inside: avoid;
    page-break-inside: avoid;
  }}
  .bullet-list, .ordered-list {{
    margin: 2pt 0 4.5pt 0;
    padding-left: 14pt;
  }}
  .bullet-list li, .ordered-list li {{
    margin-bottom: 2.2pt;
  }}
  .sub-list {{
    list-style: disc;
    margin: 1.5pt 0 1.5pt 0;
    padding-left: 13pt;
    color: var(--stone);
    font-size: 8.1pt;
  }}
  .sub-ordered-list {{
    list-style: decimal;
    margin: 1.5pt 0;
    padding-left: 15pt;
    color: var(--stone);
    font-size: 8.1pt;
  }}
  .task-list {{
    list-style: none;
    margin: 1.5pt 0 2pt 0;
    padding: 0;
  }}
  .task-item {{
    display: flex;
    align-items: flex-start;
    gap: 6.5pt;
    margin-bottom: 3pt;
    break-inside: avoid;
  }}
  .checkbox {{
    flex: 0 0 9.5pt;
    width: 9.5pt;
    height: 9.5pt;
    border: 1.1pt solid var(--control-border);
    border-radius: 2pt;
    margin-top: 2pt;
    background: #FFFFFF;
  }}
  .task-body {{
    flex: 1;
    min-width: 0;
  }}

  /* ===== Callouts ===== */
  .callout {{
    margin: 7pt 0 8pt 0;
    padding: 7.5pt 11pt;
    background: var(--teak-wash);
    border-left: 3pt solid var(--brass);
    border-radius: 0 6pt 6pt 0;
    font-size: 8.9pt;
    color: #3D2B1B;
    break-inside: avoid;
  }}

  /* ===== Code Blocks ===== */
  .code-block {{
    background: #181E1B;
    color: #F5EFE6;
    border-radius: 6pt;
    padding: 6pt 9pt;
    margin: 4pt 0 6pt 0;
    overflow: hidden;
    font-family: 'SFMono-Regular', ui-monospace, Menlo, monospace;
    font-size: 6.9pt;
    line-height: 1.4;
    white-space: pre-wrap;
    word-break: break-word;
    break-inside: avoid;
  }}
  .code-block code {{
    background: transparent;
    border: none;
    padding: 0;
    color: inherit;
    font-size: inherit;
    white-space: pre-wrap;
    word-break: break-word;
  }}

  /* ===== Tables (no outer border stub on multi-page splits) ===== */
  .table-wrap {{
    margin: 6pt 0 10pt 0;
  }}
  table {{
    width: 100%;
    border-collapse: collapse;
    font-family: 'Inter', 'Plus Jakarta Sans', sans-serif;
    font-size: 7.4pt;
    line-height: 1.36;
    font-variant-numeric: tabular-nums;
    border-bottom: 0.7pt solid var(--border);
  }}
  thead {{
    display: table-header-group;
  }}
  tr {{
    break-inside: avoid;
    page-break-inside: avoid;
  }}
  th {{
    background: var(--slateboard);
    color: var(--chalkbone);
    font-weight: 600;
    padding: 4pt 6pt;
    border-bottom: 1pt solid #16281F;
    font-size: 7.1pt;
    letter-spacing: 0.02em;
    white-space: nowrap;
  }}
  th:first-child {{
    border-top-left-radius: 5pt;
  }}
  th:last-child {{
    border-top-right-radius: 5pt;
  }}
  td {{
    padding: 3.6pt 6pt;
    border-left: 0.5pt solid var(--border);
    border-right: 0.5pt solid var(--border);
    border-bottom: 0.5pt solid var(--border);
    vertical-align: top;
    color: var(--espresso);
  }}
  td:first-child,
  td:first-child code,
  td:nth-child(2) code {{
    white-space: nowrap;
    word-break: normal;
  }}
  tbody tr:nth-child(even) td {{
    background: var(--cream-soft);
  }}
  tbody tr:last-child td {{
    border-bottom: none;
  }}
  td code {{
    font-size: 6.5pt;
    padding: 0.4pt 2.4pt;
  }}
</style>
</head>
<body>
  <section class="cover">
    <div class="cover-inner">
      <div class="cover-brand">
        <div class="cover-logo">{logo_svg}</div>
        <div class="cover-wordmark">
          <strong>Aya School</strong>
          <span>Teach · Learn · Manage</span>
        </div>
      </div>

      <div class="cover-hero">
        <span class="cover-eyebrow">{escaped_eyebrow}</span>
        <h1 class="cover-title">{escaped_title}</h1>
        <p class="cover-subtitle">{escaped_subtitle}</p>
        <hr class="cover-divider" />
      </div>

      <div>
        <div class="cover-meta">
          <div class="meta-item">
            <span>Audience</span>
            <strong>{html.escape(spec.audience)}</strong>
          </div>
          <div class="meta-item">
            <span>Scope</span>
            <strong>{html.escape(spec.scope)}</strong>
          </div>
          <div class="meta-item">
            <span>Edition</span>
            <strong>{html.escape(spec.edition)}</strong>
          </div>
        </div>
        <div class="cover-footer">
          <span>Open-source school platform · AGPL-3.0 / Apache-2.0</span>
          <a href="https://aya.shamik.app">aya.shamik.app</a>
        </div>
      </div>
    </div>
  </section>

  <main class="content">
    {body_html}
  </main>
</body>
</html>
"""


def main() -> int:
    browser = find_browser()
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    print(f"Using browser: {browser}")

    with tempfile.TemporaryDirectory(prefix="aya-pdfs-") as tmp:
        tmp_dir = Path(tmp)
        for spec in GUIDES:
            if not spec.source.exists():
                print(f"ERROR: missing source file {spec.source}", file=sys.stderr)
                return 1
            md_text = spec.source.read_text(encoding="utf-8")
            body_html = markdown_to_html(md_text, spec)
            full_html = build_html(spec, body_html)

            html_path = tmp_dir / f"{spec.output}.html"
            html_path.write_text(full_html, encoding="utf-8")
            pdf_path = OUT_DIR / spec.output

            cmd = [
                browser,
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--no-first-run",
                "--disable-background-networking",
                "--disable-extensions",
                "--no-pdf-header-footer",
                "--allow-file-access-from-files",
                f"--user-data-dir={tmp_dir / ('profile-' + spec.output)}",
                f"--print-to-pdf={pdf_path}",
                html_path.as_uri(),
            ]
            result = subprocess.run(
                cmd, capture_output=True, text=True, timeout=60
            )
            if result.returncode != 0 or not pdf_path.exists():
                print(f"ERROR generating {spec.output}: {result.stderr}", file=sys.stderr)
                return 1
            size_kb = pdf_path.stat().st_size / 1024
            print(f"Generated {pdf_path.relative_to(ROOT)} ({size_kb:.1f} KiB)")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
