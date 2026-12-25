#!/usr/bin/env python3
"""Generate cohesive Chalk & Timber (Pulli Kolam) app icons & splash assets
for Android, iOS, macOS, Windows, Linux, and Web from site/public/brand/*.svg.

Uses only Python stdlib + rsvg-convert (+ sips on macOS for RGB/sRGB iOS PNGs).
"""
from __future__ import annotations

import pathlib
import re
import struct
import subprocess
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
BRAND = ROOT / "site" / "public" / "brand"
FLUTTER = ROOT / "stacks" / "flutter"

# Brand tokens (D15: Plaster · Chalkboard · Teak · 1C-Kolam C)
CHALKBOARD = "#1F362B"
CHALKBOARD_TOP = "#254033"
CHALKBOARD_BOT = "#192C23"
PLASTER = "#F5EFE6"
NIGHT = "#141715"
TIMBER = "#D8A575"
SRGB_ICC = "/System/Library/ColorSync/Profiles/sRGB Profile.icc"


def load_svg_inner(svg_path: pathlib.Path, strip_outer_bg: bool = True) -> str:
    """Extract inner vector primitives from canonical brand SVG (SSOT)."""
    text = svg_path.read_text(encoding="utf-8")
    m = re.search(r"<svg[^>]*>(.*)</svg>", text, flags=re.S)
    if not m:
        raise RuntimeError(f"Could not parse <svg> in {svg_path}")
    inner = m.group(1)
    if strip_outer_bg:
        inner = re.sub(r'^\s*<rect\s+width="72"\s+height="72"[^/>]*/>\s*', "", inner, count=1)
    return inner.strip()


# Canonical primitives loaded directly from site/public/brand/*.svg
KOLAM_DISPLAY_INNER = load_svg_inner(BRAND / "aya-kolam-display.svg")
KOLAM_MICRO_INNER = load_svg_inner(BRAND / "aya-kolam-micro.svg")
# Pure Kolam motif (no notched outer square border) for circular/adaptive/maskable/splash targets
KOLAM_ADAPTIVE_INNER = re.sub(
    r'^\s*<path\s+d="M14 5H58[^/>]*/>\s*',
    "",
    KOLAM_DISPLAY_INNER,
    count=1,
).replace('stroke-width="2.3"', 'stroke-width="2.65"')

# Monochrome Android 13+ themed icon (pure white)
KOLAM_MONOCHROME_INNER = (
    KOLAM_ADAPTIVE_INNER
    .replace(PLASTER, "#FFFFFF")
    .replace(TIMBER, "#FFFFFF")
    .replace('stroke-width="2.65"', 'stroke-width="2.95"')
)

# Dedicated 16px micro mark (single center pulli dot + bold stroke, scaled up 1.16x)
KOLAM_16_INNER = f"""
  <g transform="translate(36 36) scale(1.16) translate(-36 -36)">
    <g stroke="{PLASTER}" stroke-width="4.4" stroke-linecap="round" stroke-linejoin="round" fill="none">
      <rect x="27" y="27" width="18" height="18" rx="3" transform="rotate(45 36 36)"/>
      <path d="M36 14C39.5 14 41.5 17 39.5 20.5L26 34C22.5 37.5 22.5 34.5 26 38L39.5 51.5C41.5 55 39.5 58 36 58C32.5 58 30.5 55 32.5 51.5L46 38C49.5 34.5 49.5 37.5 46 34L32.5 20.5C30.5 17 32.5 14 36 14Z"/>
      <path d="M14 36C14 32.5 17 30.5 20.5 32.5L34 46C37.5 49.5 34.5 49.5 38 46L51.5 32.5C55 30.5 58 32.5 58 36C58 39.5 55 41.5 51.5 39.5L38 26C34.5 22.5 37.5 22.5 34 26L20.5 39.5C17 41.5 14 39.5 14 36Z"/>
    </g>
    <circle cx="36" cy="36" r="3.4" fill="{TIMBER}"/>
  </g>
"""


def centered_group(inner: str, scale: float) -> str:
    return f'<g transform="translate(36 36) scale({scale:.4f}) translate(-36 -36)">{inner}</g>'


def svg_square_full(inner: str, bg: str = CHALKBOARD, scale: float = 0.94) -> str:
    """Full-bleed square icon (iOS AppIcon, Apple touch icon, maskable Web)."""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 72 72" fill="none">
  <rect width="72" height="72" fill="{bg}"/>
  {centered_group(inner, scale)}
</svg>
"""


def svg_rounded(inner: str, bg: str = CHALKBOARD, rx: float = 16.0, scale: float = 0.94, rim: str | None = None) -> str:
    """Rounded square icon (Android legacy, Web, Linux, Windows, splash crest)."""
    rim_el = (
        f'<rect x="0.75" y="0.75" width="70.5" height="70.5" rx="{rx - 0.5:.1f}" stroke="{rim}" stroke-width="1.2" fill="none"/>'
        if rim
        else ""
    )
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 72 72" fill="none">
  <rect width="72" height="72" rx="{rx}" fill="{bg}"/>
  {centered_group(inner, scale)}
  {rim_el}
</svg>
"""


def svg_circle(inner: str, bg: str = CHALKBOARD, scale: float = 0.80) -> str:
    """Circular icon (Android pre-API-26 ic_launcher_round fallback)."""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="192" height="192" viewBox="0 0 72 72" fill="none">
  <circle cx="36" cy="36" r="36" fill="{bg}"/>
  {centered_group(inner, scale)}
</svg>
"""


def macos_squircle_path(x: float, y: float, size: float) -> str:
    """Continuous-curvature Apple-style superellipse squircle path."""
    s = size
    k = s * 0.2237
    c = k * 0.36
    x0, y0 = x, y
    x1, y1 = x + s, y + s
    return (
        f"M {x0 + k:.2f},{y0:.2f} "
        f"L {x1 - k:.2f},{y0:.2f} "
        f"C {x1 - c:.2f},{y0:.2f} {x1:.2f},{y0 + c:.2f} {x1:.2f},{y0 + k:.2f} "
        f"L {x1:.2f},{y1 - k:.2f} "
        f"C {x1:.2f},{y1 - c:.2f} {x1 - c:.2f},{y1:.2f} {x1 - k:.2f},{y1:.2f} "
        f"L {x0 + k:.2f},{y1:.2f} "
        f"C {x0 + c:.2f},{y1:.2f} {x0:.2f},{y1 - c:.2f} {x0:.2f},{y1 - k:.2f} "
        f"L {x0:.2f},{y0 + k:.2f} "
        f"C {x0:.2f},{y0 + c:.2f} {x0 + c:.2f},{y0:.2f} {x0 + k:.2f},{y0:.2f} Z"
    )


def svg_macos_squircle(inner: str, *, small: bool = False) -> str:
    """macOS Dock icon with continuous squircle, subtle vertical tonal sheen & top rim."""
    margin = 64.0 if small else 88.0
    tile_size = 1024.0 - 2.0 * margin
    sq_path = macos_squircle_path(margin, margin, tile_size)
    shadow_def = (
        ""
        if small
        else """
    <filter id="dockShadow" x="0" y="0" width="1024" height="1024" filterUnits="userSpaceOnUse">
      <feDropShadow dx="0" dy="10" stdDeviation="14" flood-color="#000000" flood-opacity="0.22"/>
    </filter>"""
    )
    filter_attr = "" if small else ' filter="url(#dockShadow)"'
    inner_scale = (tile_size / 72.0) * (0.94 if not small else 1.0)
    offset = 512.0 - 36.0 * inner_scale
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 1024 1024" fill="none">
  <defs>
    <linearGradient id="slateSheen" x1="512" y1="{margin:.0f}" x2="512" y2="{margin + tile_size:.0f}" gradientUnits="userSpaceOnUse">
      <stop offset="0%" stop-color="{CHALKBOARD_TOP}"/>
      <stop offset="100%" stop-color="{CHALKBOARD_BOT}"/>
    </linearGradient>
    <clipPath id="sqClip">
      <path d="{sq_path}"/>
    </clipPath>
    {shadow_def}
  </defs>
  <path d="{sq_path}" fill="url(#slateSheen)"{filter_attr}/>
  <path d="{sq_path}" stroke="{PLASTER}" stroke-opacity="0.14" stroke-width="3" fill="none" clip-path="url(#sqClip)"/>
  <g transform="translate({offset:.3f} {offset:.3f}) scale({inner_scale:.5f})">
    {inner}
  </g>
</svg>
"""


def svg_safe_foreground(inner: str, scale_pct: float) -> str:
    """Transparent foreground centered inside 108dp Android adaptive / SplashScreen canvas."""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="432" height="432" viewBox="0 0 72 72" fill="none">
  {centered_group(inner, scale_pct)}
</svg>
"""


def svg_ios_tinted() -> str:
    """iOS 18 tinted 1024x1024 icon (pure white Kolam on transparent/black base)."""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 72 72" fill="none">
  <rect width="72" height="72" fill="#000000"/>
  {centered_group(KOLAM_MONOCHROME_INNER, 0.90)}
</svg>
"""


def render_svg(svg_text: str, out_path: pathlib.Path, size: int, tmpdir: pathlib.Path) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    tmp_svg = tmpdir / "input.svg"
    tmp_svg.write_text(svg_text, encoding="utf-8")
    subprocess.run(
        ["rsvg-convert", "-w", str(size), "-h", str(size), "-o", str(out_path), str(tmp_svg)],
        check=True,
    )


def strip_alpha_and_tag_srgb(path: pathlib.Path) -> None:
    """Drop alpha channel and attach sRGB ICC profile for App Store Connect / Display P3 parity."""
    tmp_bmp = path.with_suffix(".tmp.bmp")
    subprocess.run(["sips", "-s", "format", "bmp", str(path), "--out", str(tmp_bmp)], check=True, stdout=subprocess.DEVNULL)
    subprocess.run(["sips", "-s", "format", "png", str(tmp_bmp), "--out", str(path)], check=True, stdout=subprocess.DEVNULL)
    tmp_bmp.unlink(missing_ok=True)
    if pathlib.Path(SRGB_ICC).exists():
        subprocess.run(["sips", "--matchTo", SRGB_ICC, str(path)], check=True, stdout=subprocess.DEVNULL)


def write_ico(png_paths_and_sizes: list[tuple[pathlib.Path, int]], out_ico: pathlib.Path) -> None:
    """Write a Vista+ PNG-in-ICO multi-resolution Windows icon."""
    out_ico.parent.mkdir(parents=True, exist_ok=True)
    blobs = [(sz, p.read_bytes()) for p, sz in png_paths_and_sizes]
    header = struct.pack("<HHH", 0, 1, len(blobs))
    entries = bytearray()
    offset = 6 + 16 * len(blobs)
    for sz, data in blobs:
        w = 0 if sz >= 256 else sz
        h = 0 if sz >= 256 else sz
        entries.extend(struct.pack("<BBBBHHII", w, h, 0, 0, 1, 32, len(data), offset))
        offset += len(data)
    with out_ico.open("wb") as f:
        f.write(header)
        f.write(entries)
        for _, data in blobs:
            f.write(data)


def main() -> None:
    with tempfile.TemporaryDirectory() as td:
        tmp = pathlib.Path(td)

        # --- Android ---
        android_res = FLUTTER / "android" / "app" / "src" / "main" / "res"
        # Clean legacy unqualified drawable PNGs that caused 3x-4x mdpi upscaling
        for stale in ["ic_launcher_foreground.png", "ic_launcher_monochrome.png", "splash_logo.png", "splash_icon_v31.png"]:
            (android_res / "drawable" / stale).unlink(missing_ok=True)

        # Legacy launcher + circular round fallback per density
        for density, sz in [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)]:
            inner = KOLAM_MICRO_INNER if sz <= 48 else KOLAM_DISPLAY_INNER
            render_svg(svg_rounded(inner, scale=0.94), android_res / f"mipmap-{density}" / "ic_launcher.png", sz, tmp)
            render_svg(svg_circle(KOLAM_ADAPTIVE_INNER, scale=0.80), android_res / f"mipmap-{density}" / "ic_launcher_round.png", sz, tmp)

        # Proper xxxhdpi adaptive icon foreground (Kolam-only @ 78% inside 66dp safe zone), mono (@ 70%), and Android 12+ splash icon (transparent @ 64%)
        render_svg(svg_safe_foreground(KOLAM_ADAPTIVE_INNER, 0.78), android_res / "drawable-xxxhdpi" / "ic_launcher_foreground.png", 432, tmp)
        render_svg(svg_safe_foreground(KOLAM_MONOCHROME_INNER, 0.70), android_res / "drawable-xxxhdpi" / "ic_launcher_monochrome.png", 432, tmp)
        render_svg(svg_safe_foreground(KOLAM_ADAPTIVE_INNER, 0.64), android_res / "drawable-xxxhdpi" / "splash_icon_v31.png", 432, tmp)

        # Pre-API-31 splash logo sized per density (96dp physical target)
        for density, sz in [("mdpi", 96), ("hdpi", 144), ("xhdpi", 192), ("xxhdpi", 288), ("xxxhdpi", 384)]:
            render_svg(
                svg_rounded(KOLAM_DISPLAY_INNER, rx=16, scale=0.94, rim="rgba(216,165,117,0.30)"),
                android_res / f"drawable-{density}" / "splash_logo.png",
                sz,
                tmp,
            )

        # --- iOS ---
        ios_icons = FLUTTER / "ios" / "Runner" / "Assets.xcassets" / "AppIcon.appiconset"
        ios_specs = [
            ("Icon-App-20x20@1x.png", 20, 20),
            ("Icon-App-20x20@2x.png", 40, 20),
            ("Icon-App-20x20@3x.png", 60, 20),
            ("Icon-App-29x29@1x.png", 29, 29),
            ("Icon-App-29x29@2x.png", 58, 29),
            ("Icon-App-29x29@3x.png", 87, 29),
            ("Icon-App-40x40@1x.png", 40, 40),
            ("Icon-App-40x40@2x.png", 80, 40),
            ("Icon-App-40x40@3x.png", 120, 40),
            ("Icon-App-60x60@2x.png", 120, 60),
            ("Icon-App-60x60@3x.png", 180, 60),
            ("Icon-App-76x76@1x.png", 76, 76),
            ("Icon-App-76x76@2x.png", 152, 76),
            ("Icon-App-83.5x83.5@2x.png", 167, 83.5),
            ("Icon-App-1024x1024@1x.png", 1024, 1024),
        ]
        for fname, px, pt in ios_specs:
            # Switch optical mark by point size (<= 29pt), not pixels
            if px <= 20:
                svg = svg_square_full(KOLAM_16_INNER, scale=0.90)
            elif pt <= 29:
                svg = svg_square_full(KOLAM_MICRO_INNER, scale=0.92)
            else:
                svg = svg_square_full(KOLAM_DISPLAY_INNER, scale=0.92)
            out = ios_icons / fname
            render_svg(svg, out, px, tmp)
            strip_alpha_and_tag_srgb(out)

        # iOS 18 Dark & Tinted 1024x1024 variants
        dark_out = ios_icons / "Icon-App-1024x1024-dark.png"
        render_svg(svg_square_full(KOLAM_DISPLAY_INNER, bg=NIGHT, scale=0.92), dark_out, 1024, tmp)
        strip_alpha_and_tag_srgb(dark_out)
        tinted_out = ios_icons / "Icon-App-1024x1024-tinted.png"
        render_svg(svg_ios_tinted(), tinted_out, 1024, tmp)
        strip_alpha_and_tag_srgb(tinted_out)

        # iOS LaunchScreen crest (112pt target) with subtle brass rim for dark mode contrast
        ios_launch = FLUTTER / "ios" / "Runner" / "Assets.xcassets" / "LaunchImage.imageset"
        for fname, sz in [("LaunchImage.png", 112), ("LaunchImage@2x.png", 224), ("LaunchImage@3x.png", 336)]:
            render_svg(
                svg_rounded(KOLAM_DISPLAY_INNER, rx=16, scale=0.94, rim="rgba(216,165,117,0.30)"),
                ios_launch / fname,
                sz,
                tmp,
            )

        # --- macOS ---
        mac_icons = FLUTTER / "macos" / "Runner" / "Assets.xcassets" / "AppIcon.appiconset"
        for sz in [16, 32, 64, 128, 256, 512, 1024]:
            if sz == 16:
                svg = svg_macos_squircle(KOLAM_16_INNER, small=True)
            elif sz == 32:
                svg = svg_macos_squircle(KOLAM_MICRO_INNER, small=True)
            else:
                svg = svg_macos_squircle(KOLAM_DISPLAY_INNER, small=False)
            render_svg(svg, mac_icons / f"app_icon_{sz}.png", sz, tmp)

        # --- Windows ---
        win_pairs: list[tuple[pathlib.Path, int]] = []
        for sz in [16, 24, 32, 48, 64, 128, 256]:
            if sz == 16:
                inner, sc = KOLAM_16_INNER, 0.96
            elif sz <= 32:
                inner, sc = KOLAM_MICRO_INNER, 0.96
            else:
                inner, sc = KOLAM_DISPLAY_INNER, 0.94
            p = tmp / f"win_{sz}.png"
            render_svg(svg_rounded(inner, rx=14, scale=sc), p, sz, tmp)
            win_pairs.append((p, sz))
        write_ico(win_pairs, FLUTTER / "windows" / "runner" / "resources" / "app_icon.ico")

        # --- Linux ---
        linux_assets = FLUTTER / "linux" / "runner" / "assets"
        render_svg(svg_rounded(KOLAM_DISPLAY_INNER, rx=16, scale=0.94), linux_assets / "aya.png", 512, tmp)

        # --- Web PWA ---
        web_dir = FLUTTER / "web"
        (web_dir / "favicon.svg").write_text(
            svg_rounded(KOLAM_MICRO_INNER, rx=16, scale=0.94).replace('width="1024" height="1024"', 'width="72" height="72"'),
            encoding="utf-8",
        )
        render_svg(svg_rounded(KOLAM_16_INNER, rx=16, scale=0.96), web_dir / "favicon.png", 32, tmp)
        render_svg(svg_rounded(KOLAM_DISPLAY_INNER, rx=16, scale=0.94), web_dir / "icons" / "Icon-192.png", 192, tmp)
        render_svg(svg_rounded(KOLAM_DISPLAY_INNER, rx=16, scale=0.94), web_dir / "icons" / "Icon-512.png", 512, tmp)
        # W3C maskable 80% safe zone: Kolam-only motif @ 0.80 scale on full-bleed #1F362B
        render_svg(svg_square_full(KOLAM_ADAPTIVE_INNER, scale=0.80), web_dir / "icons" / "Icon-maskable-192.png", 192, tmp)
        render_svg(svg_square_full(KOLAM_ADAPTIVE_INNER, scale=0.80), web_dir / "icons" / "Icon-maskable-512.png", 512, tmp)
        touch_out = web_dir / "icons" / "apple-touch-icon.png"
        render_svg(svg_square_full(KOLAM_DISPLAY_INNER, scale=0.92), touch_out, 180, tmp)
        strip_alpha_and_tag_srgb(touch_out)

    print("ALL_PLATFORM_BRANDING_V2_GENERATED")


if __name__ == "__main__":
    main()
