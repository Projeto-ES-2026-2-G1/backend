#!/usr/bin/env python3
"""Testes do parser de veredito usado pelo gate do opencode-review."""
import os
import subprocess
import sys
import tempfile
import unittest

SCRIPT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "review-verdict.py")


def run_verdict(text):
    with tempfile.NamedTemporaryFile("w", suffix=".md", delete=False, encoding="utf-8") as f:
        f.write(text)
        path = f.name
    try:
        result = subprocess.run([sys.executable, SCRIPT, path], capture_output=True, text=True)
        return result.returncode, result.stdout
    finally:
        os.unlink(path)


class ReviewVerdictTest(unittest.TestCase):
    def test_pass_then_block_fails(self):
        code, out = run_verdict("achados\nVERDICT: PASS\n\nmais achados\nVERDICT: BLOCK\n")
        self.assertEqual(code, 1)
        self.assertIn("Veredito: BLOCK", out)

    def test_block_then_pass_succeeds(self):
        code, out = run_verdict("resumo\nVERDICT: BLOCK\n\ncorrigido\nVERDICT: PASS\n")
        self.assertEqual(code, 0)
        self.assertIn("Veredito: PASS", out)

    def test_no_verdict_passes_with_warning(self):
        code, out = run_verdict("só um resumo sem veredito\n")
        self.assertEqual(code, 0)
        self.assertIn("::warning::", out)

    def test_verdict_without_space_is_ignored(self):
        code, out = run_verdict("algo VERDICT:BLOCK no meio do texto\n")
        self.assertEqual(code, 0)
        self.assertIn("Veredito: NONE", out)

    def test_missing_file_fails(self):
        result = subprocess.run(
            [sys.executable, SCRIPT, "/nonexistent/round3.md"],
            capture_output=True,
            text=True,
        )
        self.assertNotEqual(result.returncode, 0)


if __name__ == "__main__":
    unittest.main()
