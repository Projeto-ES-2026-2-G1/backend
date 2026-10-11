#!/usr/bin/env python3
"""Falha quando o veredito da revisão é BLOCK.

Lê o JSON de comentários do PR (API /issues/{n}/comments) e procura o
último comentário do github-actions[bot] contendo um veredito
"VERDICT: BLOCK" ou "VERDICT: PASS".
"""
import json
import sys


def main() -> int:
    path = sys.argv[1]
    try:
        with open(path) as f:
            comments = json.load(f)
    except Exception:
        comments = []

    verdict = "NONE"
    for comment in reversed(comments):
        login = (comment.get("user") or {}).get("login", "")
        body = comment.get("body") or ""
        if login == "github-actions[bot]" and "VERDICT:" in body:
            verdict = "BLOCK" if "VERDICT: BLOCK" in body else "PASS"
            break

    print(f"Veredito: {verdict}")
    if verdict == "BLOCK":
        print("::error::Apontamentos confirmados pela revisão. Corrija antes do merge.")
        return 1
    if verdict == "NONE":
        print("::warning::Nenhum veredito encontrado nos comentários do bot.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
