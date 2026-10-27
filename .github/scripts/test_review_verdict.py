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
    def test_final_block_fails(self):
        code, out = run_verdict("achados\nVERDICT: BLOCK\n")
        self.assertEqual(code, 1)
        self.assertIn("Veredito: BLOCK", out)

    def test_final_pass_succeeds(self):
        code, out = run_verdict("resumo\nVERDICT: PASS\n")
        self.assertEqual(code, 0)
        self.assertIn("Veredito: PASS", out)

    def test_mid_text_verdict_does_not_bypass_final_verdict(self):
        text = "nota: pense em VERDICT: BLOCK\n\nresumo final\nVERDICT: PASS\n"
        code, out = run_verdict(text)
        self.assertEqual(code, 0)
        self.assertIn("Veredito: PASS", out)

    def test_mid_text_verdict_without_final_line_fails_closed(self):
        text = "um exemplo seria VERDICT: PASS\nmas não há veredito no fim\n"
        code, out = run_verdict(text)
        self.assertEqual(code, 2)
        self.assertIn("Veredito: NONE", out)
        self.assertIn("::error::", out)

    def test_verdict_without_space_fails_closed(self):
        code, out = run_verdict("algo VERDICT:BLOCK no meio do texto\n")
        self.assertEqual(code, 2)
        self.assertIn("Veredito: NONE", out)

    def test_empty_output_fails_closed(self):
        code, out = run_verdict("")
        self.assertEqual(code, 2)
        self.assertIn("::error::", out)

    def test_missing_file_fails(self):
        result = subprocess.run(
            [sys.executable, SCRIPT, "/nonexistent/round3.md"],
            capture_output=True,
            text=True,
        )
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Arquivo não encontrado", result.stdout)


if __name__ == "__main__":
    unittest.main()
