#!/usr/bin/env python3
"""Monta o payload JSON do comentário de conclusão da revisão.

Uso: publish-comment.py <arquivo-de-texto> <url-do-run>

Imprime no stdout o JSON {"body": "..."} pronto para o POST em
/repos/{owner}/{repo}/issues/{n}/comments.
"""
import json
import os
import sys


def main() -> int:
    if len(sys.argv) != 3:
        print("uso: publish-comment.py <arquivo-de-texto> <url-do-run>", file=sys.stderr)
        return 2
    path, run_url = sys.argv[1], sys.argv[2]
    if not os.path.exists(path):
        print(f"::error::Arquivo não encontrado: {path}", file=sys.stderr)
        return 2
    with open(path) as f:
        text = f.read().rstrip()
    body = f"{text}\n\n---\n\n[github run]({run_url})"
    print(json.dumps({"body": body}))
    return 0


if __name__ == "__main__":
    sys.exit(main())
