#!/usr/bin/env python3
"""Stdlib unit and regression tests for scripts/build-guide-pdfs.py."""

from __future__ import annotations

import importlib.util
import sys
import time
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCRIPT_PATH = ROOT / "scripts" / "build-guide-pdfs.py"


def load_pdf_builder():
    spec = importlib.util.spec_from_file_location("build_guide_pdfs", SCRIPT_PATH)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Unable to load {SCRIPT_PATH}")
    module = importlib.util.module_from_spec(spec)
    sys.modules["build_guide_pdfs"] = module
    spec.loader.exec_module(module)
    return module


pdf_builder = load_pdf_builder()


def make_dummy_spec(
    *,
    title: str = "Test Guide",
    role_accents: bool = False,
    day_cards: bool = False,
):
    return pdf_builder.GuideSpec(
        source=ROOT / "docs" / "guides" / "DEVELOPER_SETUP.md",
        output="test.pdf",
        eyebrow="Test Eyebrow",
        title=title,
        subtitle="Test subtitle",
        audience="Developers",
        scope="Unit Test",
        edition="Dec 2026",
        role_accents=role_accents,
        day_cards=day_cards,
    )


class TestBuildGuidePdfsParser(unittest.TestCase):
    def test_nested_ordered_sublist_inside_bullet(self) -> None:
        md = (
            "# Title\n\n"
            "- **Before opening a PR:**\n"
            '  1. Sign off every commit for DCO 1.1: `git commit -s -m "fix: short description"`\n'
            "  2. Never commit `.env`, keys, keystores, `legacy/`, or real student data.\n"
            "  3. Confirm PR focus matches [`CONTRIBUTING.md`](../../CONTRIBUTING.md).\n"
            "  4. Run the relevant `make check-*` commands and paste the results in your PR description.\n"
        )
        out = pdf_builder.markdown_to_html(md, make_dummy_spec())
        self.assertIn('<ul class="bullet-list">', out)
        self.assertIn('<ol class="sub-list sub-ordered-list">', out)
        self.assertIn("Before opening a PR:", out)
        self.assertIn("Sign off every commit for DCO 1.1:", out)
        self.assertIn("Run the relevant", out)
        self.assertEqual(out.count("<ol class=\"sub-list sub-ordered-list\">"), 1)
        self.assertEqual(out.count("</ol>"), 1)

    def test_nested_bullet_sublist_inside_ordered_list(self) -> None:
        md = (
            "# DB Reference\n\n"
            "1. **Tenant ID convention:**\n"
            "   - `school_id = 1` — Public synthetic demo school.\n"
            "   - `school_id = 2` — Reserved hidden test school.\n"
            "   - `school_id >= 3` — Real pilot and production schools.\n"
            "2. **Scoped resets only:** Delete only `school_id = 1` rows.\n"
        )
        out = pdf_builder.markdown_to_html(md, make_dummy_spec())
        self.assertIn('<ol class="ordered-list">', out)
        self.assertIn('<ul class="sub-list">', out)
        self.assertIn("<code>school_id = 1</code>", out)
        self.assertIn("<strong>Scoped resets only:</strong>", out)

    def test_indented_ordered_list_and_mixed_nested_runs(self) -> None:
        md = (
            "# Indented\n\n"
            "  1. Alpha\n"
            "  2. Beta\n"
            "    - Beta bullet\n"
            "    1. Beta nested one\n\n"
            "- Parent bullet\n"
            "  - Child bullet\n"
            "  1. Child ordered one\n"
            "  2. Child ordered two\n"
            "  - Trailing bullet\n"
        )
        out = pdf_builder.markdown_to_html(md, make_dummy_spec())
        self.assertIn('<ol class="ordered-list">', out)
        self.assertIn("<li>Alpha</li>", out)
        self.assertIn(
            '<ul class="sub-list"><li>Beta bullet</li></ul>'
            '<ol class="sub-list sub-ordered-list"><li>Beta nested one</li></ol>',
            out,
        )
        self.assertIn(
            '<ul class="sub-list"><li>Child bullet</li></ul>'
            '<ol class="sub-list sub-ordered-list"><li>Child ordered one</li><li>Child ordered two</li></ol>'
            '<ul class="sub-list"><li>Trailing bullet</li></ul>',
            out,
        )

    def test_headings_hr_and_adversarial_zero_progress_inputs(self) -> None:
        adversarial_cases = [
            "  1. orphan",
            "# Body H1",
            "##### H5 heading",
            "###### H6 heading",
            "#nospace",
            "# ",
            "---text",
            "***",
            "___",
            "- ",
            "1. ",
            "```python\nprint('unclosed')",
            "foo | bar\nnot a separator",
            "- item\n  > ",
            "Paragraph line\n#nospace\n---text\n1. \n- ",
        ]
        spec = make_dummy_spec()
        for case in adversarial_cases:
            with self.subTest(case=case):
                t0 = time.monotonic()
                rendered = pdf_builder.markdown_to_html(case, spec)
                elapsed = time.monotonic() - t0
                self.assertLess(elapsed, 0.5)
                self.assertIsInstance(rendered, str)

        headings_out = pdf_builder.markdown_to_html(
            "# Top\n\n# Body H1\n\n##### H5\n\n###### H6\n\n***\n\n___\n", spec
        )
        self.assertIn("<h1>Body H1</h1>", headings_out)
        self.assertIn("<h5>H5</h5>", headings_out)
        self.assertIn("<h6>H6</h6>", headings_out)
        self.assertEqual(headings_out.count('<hr class="section-rule" />'), 2)

    def test_smoke_all_four_real_guides(self) -> None:
        self.assertEqual(len(pdf_builder.GUIDES), 4)
        for spec in pdf_builder.GUIDES:
            with self.subTest(guide=spec.output):
                self.assertTrue(spec.source.exists(), f"Missing {spec.source}")
                md_text = spec.source.read_text(encoding="utf-8")
                t0 = time.monotonic()
                body_html = pdf_builder.markdown_to_html(md_text, spec)
                full_html = pdf_builder.build_html(spec, body_html)
                elapsed = time.monotonic() - t0
                self.assertLess(elapsed, 1.0)
                self.assertGreater(len(body_html), 500)
                self.assertIn(".sub-ordered-list", full_html)
                self.assertIn("<main class=\"content\">", full_html)

                if spec.output == "aya-developer-setup-guide.pdf":
                    self.assertIn('<ol class="sub-list sub-ordered-list">', body_html)
                    self.assertIn("Sign off every commit for DCO 1.1:", body_html)
                if spec.output == "aya-database-reference.pdf":
                    self.assertIn('<ol class="ordered-list">', body_html)
                    self.assertIn('<ul class="sub-list">', body_html)


if __name__ == "__main__":
    unittest.main()
