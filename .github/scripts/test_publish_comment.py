#!/usr/bin/env python3
"""Testes do montador de payload do comentário de conclusão da revisão."""
import json
import os
import subprocess
import sys
import tempfile
import unittest

SCRIPT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "publish-comment.py")

RUN_URL = "https://github.com/o/r/actions/runs/42"


def run_publish(text, run_url=RUN_URL):
    with tempfile.NamedTemporaryFile("w", suffix=".md", delete=False, encoding="utf-8") as f:
        f.write(text)
        path = f.name
    try:
        result = subprocess.run(
            [sys.executable, SCRIPT, path, run_url],
            capture_output=True,
            text=True,
        )
        return result.returncode, result.stdout, result.stderr
    finally:
        os.unlink(path)


class PublishCommentTest(unittest.TestCase):
    def test_emits_valid_json_with_text_and_footer(self):
        code, out, _ = run_publish("## Revisão\nachados do round 3\n\nVERDICT: PASS\n")
        self.assertEqual(code, 0)
        payload = json.loads(out)
        body = payload["body"]
        self.assertIn("achados do round 3", body)
        self.assertIn("VERDICT: PASS", body)
        self.assertIn(f"[github run]({RUN_URL})", body)

    def test_wrong_arguments_exit_2(self):
        # argumentos a menos
        result = subprocess.run([sys.executable, SCRIPT], capture_output=True, text=True)
        self.assertEqual(result.returncode, 2)
        self.assertIn("uso:", result.stderr)

        # argumentos a mais
        result = subprocess.run(
            [sys.executable, SCRIPT, "round3.md", RUN_URL, "extra"],
            capture_output=True,
            text=True,
        )
        self.assertEqual(result.returncode, 2)
        self.assertIn("uso:", result.stderr)


if __name__ == "__main__":
    unittest.main()
