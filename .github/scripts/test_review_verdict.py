#!/usr/bin/env python3
"""Testes do parser de veredito usado pelo gate do opencode-review."""
import json
import os
import subprocess
import sys
import tempfile
import unittest

SCRIPT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "review-verdict.py")


def run_verdict(comments):
    with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
        json.dump(comments, f)
        path = f.name
    try:
        result = subprocess.run([sys.executable, SCRIPT, path], capture_output=True, text=True)
        return result.returncode, result.stdout
    finally:
        os.unlink(path)


def bot(body):
    return {"user": {"login": "github-actions[bot]"}, "body": body}


def app_bot(body):
    return {"user": {"login": "opencode-agent[bot]"}, "body": body}


def human(body):
    return {"user": {"login": "samubbrando"}, "body": body}


class ReviewVerdictTest(unittest.TestCase):
    def test_latest_bot_block_fails(self):
        code, out = run_verdict([
            bot("achados\nVERDICT: PASS"),
            human("VERDICT: BLOCK"),
            bot("resumo\nVERDICT: BLOCK"),
        ])
        self.assertEqual(code, 1)
        self.assertIn("Veredito: BLOCK", out)

    def test_latest_bot_pass_succeeds(self):
        code, out = run_verdict([
            bot("resumo\nVERDICT: BLOCK"),
            bot("corrigido\nVERDICT: PASS"),
        ])
        self.assertEqual(code, 0)
        self.assertIn("Veredito: PASS", out)

    def test_human_verdict_is_ignored(self):
        code, out = run_verdict([
            bot("resumo\nVERDICT: PASS"),
            human("VERDICT: BLOCK"),
        ])
        self.assertEqual(code, 0)
        self.assertIn("Veredito: PASS", out)

    def test_app_bot_verdict_is_used(self):
        code, out = run_verdict([app_bot("resumo\nVERDICT: BLOCK")])
        self.assertEqual(code, 1)
        self.assertIn("Veredito: BLOCK", out)

    def test_no_verdict_passes_with_warning(self):
        code, out = run_verdict([bot("só um resumo sem veredito")])
        self.assertEqual(code, 0)
        self.assertIn("Veredito: NONE", out)
        self.assertIn("::warning::", out)

    def test_malformed_json_fails(self):
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write("{not json")
            path = f.name
        try:
            result = subprocess.run([sys.executable, SCRIPT, path], capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
        finally:
            os.unlink(path)


if __name__ == "__main__":
    unittest.main()
